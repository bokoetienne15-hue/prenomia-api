import bpy, sys, os, math, importlib
from mathutils import Vector

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))

# Start from a clean Blender scene.
bpy.ops.object.select_all(action="SELECT")
bpy.ops.object.delete(use_global=False)

def dynamic_import(package_suffix, symbol):
    for module_name in list(sys.modules):
        if module_name.endswith(package_suffix):
            module = importlib.import_module(module_name)
            if hasattr(module, symbol):
                return getattr(module, symbol)
    raise RuntimeError("MPFB module not loaded: " + package_suffix)

HumanService = dynamic_import("mpfb.services.humanservice", "HumanService")
TargetService = dynamic_import("mpfb.services.targetservice", "TargetService")
HumanObjectProperties = dynamic_import("mpfb.entities.objectproperties", "HumanObjectProperties")

# MPFB creates a true human basemesh with facial topology, hands and feet.
human = HumanService.create_human()
HumanObjectProperties.set_value("gender", 0.0, entity_reference=human)   # male
HumanObjectProperties.set_value("african", 1.0, entity_reference=human)
HumanObjectProperties.set_value("asian", 0.0, entity_reference=human)
HumanObjectProperties.set_value("caucasian", 0.0, entity_reference=human)
TargetService.reapply_macro_details(human)

# Apply a warm dark skin material to the complete human mesh.
skin = bpy.data.materials.new("Deep warm brown skin")
skin.diffuse_color = (0.20, 0.085, 0.045, 1)
skin.use_nodes = True
bsdf = skin.node_tree.nodes.get("Principled BSDF")
bsdf.inputs["Base Color"].default_value = (0.20, 0.085, 0.045, 1)
bsdf.inputs["Roughness"].default_value = 0.48
for obj in [human] + list(human.children_recursive):
    if obj.type == "MESH" and (obj == human or "basemesh" in obj.name.lower()):
        obj.data.materials.clear()
        obj.data.materials.append(skin)

# Attach a game-ready human skeleton.
HumanService.add_builtin_rig(human, "game_engine")

# Studio floor, camera and cinematic soft lighting.
floor_mat = bpy.data.materials.new("Studio charcoal")
floor_mat.diffuse_color = (0.018, 0.025, 0.04, 1)
bpy.ops.mesh.primitive_plane_add(size=200, location=(0, 0, -0.02))
floor = bpy.context.object
floor.name = "Studio floor"
floor.data.materials.append(floor_mat)

def point(obj, target):
    obj.rotation_euler = (Vector(target) - obj.location).to_track_quat("-Z", "Y").to_euler()

bpy.ops.object.camera_add(location=(3.2, -7.8, 2.5))
camera = bpy.context.object
camera.data.lens = 58
point(camera, (0, 0, 0.95))
scene = bpy.context.scene
scene.camera = camera

def area(name, location, power, color, size):
    bpy.ops.object.light_add(type="AREA", location=location)
    light = bpy.context.object
    light.name = name
    light.data.energy = power
    light.data.color = color
    light.data.shape = "DISK"
    light.data.size = size
    point(light, (0, 0, 1.0))

area("Large soft key", (4, -4, 5), 850, (1.0, 0.78, 0.62), 4.0)
area("Cool fill", (-4, -2, 2.8), 550, (0.48, 0.65, 1.0), 3.5)
area("Warm rim", (1.5, 3.5, 4), 1000, (1.0, 0.18, 0.10), 2.5)

scene.render.engine = "BLENDER_EEVEE_NEXT"
scene.eevee.taa_render_samples = 64
scene.render.resolution_x = 1200
scene.render.resolution_y = 1600
scene.render.resolution_percentage = 100
scene.render.image_settings.file_format = "PNG"
scene.render.film_transparent = False
scene.world.color = (0.025, 0.03, 0.045)
scene.view_settings.view_transform = "AgX"
scene.render.filepath = os.path.join(ROOT, "human-preview.png")

# Save the native Blender scene and render the real MPFB character.
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(ROOT, "rider-human.blend"))
bpy.ops.render.render(write_still=True)

# Export the rigged character only as FBX for the Godot project.
bpy.ops.object.select_all(action="DESELECT")
human.select_set(True)
for child in human.children_recursive:
    child.select_set(True)
bpy.context.view_layer.objects.active = human
bpy.ops.export_scene.fbx(filepath=os.path.join(ROOT, "rider-human.fbx"),
                         use_selection=True, add_leaf_bones=False,
                         bake_anim=False, path_mode="COPY")
print("MPFB HUMAN RENDER AND FBX EXPORT COMPLETE")
