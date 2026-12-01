import bpy, sys, os, math, importlib
from mathutils import Vector

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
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

def make_human(gender, name, x):
    h = HumanService.create_human()
    h.name = name
    HumanObjectProperties.set_value("gender", gender, entity_reference=h)
    HumanObjectProperties.set_value("african", 1.0, entity_reference=h)
    HumanObjectProperties.set_value("asian", 0.0, entity_reference=h)
    HumanObjectProperties.set_value("caucasian", 0.0, entity_reference=h)
    TargetService.reapply_macro_details(h)
    h.location.x = x
    skin = bpy.data.materials.get("Deep warm brown skin") or bpy.data.materials.new("Deep warm brown skin")
    skin.diffuse_color = (0.25, 0.105, 0.058, 1)
    skin.use_nodes = True
    skin.node_tree.nodes.get("Principled BSDF").inputs["Base Color"].default_value = (0.25, 0.105, 0.058, 1)
    skin.node_tree.nodes.get("Principled BSDF").inputs["Roughness"].default_value = 0.46
    for obj in [h] + list(h.children_recursive):
        if obj.type == "MESH" and (obj == h or "basemesh" in obj.name.lower()):
            obj.data.materials.clear()
            obj.data.materials.append(skin)
    HumanService.add_builtin_rig(h, "game_engine")
    return h

male = make_human(0.0, "Rider_Male_Original", -0.82)
female = make_human(1.0, "Rider_Female_New", 0.82)

# Create separate, clearly modeled racing outfit pieces and parent them to the female character.
def material(name, color, rough=0.48, metallic=0.0):
    m = bpy.data.materials.get(name) or bpy.data.materials.new(name)
    m.diffuse_color = (*color, 1)
    m.use_nodes = True
    p = m.node_tree.nodes.get("Principled BSDF")
    p.inputs["Base Color"].default_value = (*color, 1)
    p.inputs["Roughness"].default_value = rough
    p.inputs["Metallic"].default_value = metallic
    return m

red = material("Racing suit - vivid crimson", (0.52, 0.018, 0.035), 0.34)
black = material("Racing suit - carbon black", (0.018, 0.023, 0.032), 0.42)
white = material("Racing suit - ceramic white", (0.82, 0.86, 0.9), 0.32)
gold = material("Suit hardware", (0.48, 0.31, 0.09), 0.25, 0.65)
hairmat = material("Natural black hair", (0.012, 0.008, 0.009), 0.3)
lipmat = material("Natural rose lip accent", (0.32, 0.055, 0.07), 0.38)

def uv_piece(name, loc, scale, mat, parent=female):
    bpy.ops.mesh.primitive_uv_sphere_add(segments=24, ring_count=16, location=loc)
    o=bpy.context.object; o.name=name; o.scale=scale
    bpy.ops.object.shade_smooth()
    o.data.materials.append(mat)
    o.parent=parent
    o.matrix_parent_inverse=parent.matrix_world.inverted()
    return o

def cylinder_piece(name, loc, radius, depth, mat, parent=female, scale_y=1.0):
    bpy.ops.mesh.primitive_cylinder_add(vertices=24, radius=radius, depth=depth, location=loc)
    o=bpy.context.object; o.name=name; o.scale.y=scale_y
    bpy.ops.object.shade_smooth(); o.data.materials.append(mat)
    o.parent=parent; o.matrix_parent_inverse=parent.matrix_world.inverted()
    return o

# Jacket torso, shoulder armor, sleeves, waist and fitted trousers.
uv_piece("Female suit jacket", (0.82, 0, 1.16), (0.29, 0.19, 0.36), red)
uv_piece("Jacket chest panel", (0.82, -0.155, 1.22), (0.19, 0.045, 0.22), black)
uv_piece("White chest racing stripe", (0.82, -0.196, 1.26), (0.045, 0.018, 0.19), white)
uv_piece("Protective waist", (0.82, 0, 0.91), (0.255, 0.17, 0.12), black)
for side in (-1,1):
    x=0.82+side*0.30
    uv_piece("Shoulder hard armor", (x,0,1.37), (0.14,0.19,0.14), black)
    uv_piece("Shoulder red plate", (x,-0.12,1.39), (0.10,0.075,0.075), red)
    cylinder_piece("Racing sleeve", (x+side*0.035,0,1.16), 0.105, 0.40, red, scale_y=1.0)
    uv_piece("White sleeve stripe", (x+side*0.035,-0.096,1.17), (0.035,0.018,0.15), white)
    uv_piece("Glove", (x+side*0.08,-0.01,0.91), (0.09,0.105,0.085), black)
    legx=0.82+side*0.14
    cylinder_piece("Armored racing trousers", (legx,0,0.60), 0.115, 0.62, black)
    uv_piece("Red thigh panel", (legx,-0.105,0.70), (0.07,0.025,0.18), red)
    uv_piece("Knee protector", (legx,-0.12,0.43), (0.105,0.055,0.09), white)
    uv_piece("Racing boot", (legx,-0.07,0.13), (0.105,0.20,0.16), black)
    uv_piece("Boot red detail", (legx,-0.20,0.16), (0.07,0.018,0.07), red)

# A styled, visible long braided hairstyle: scalp cap plus curved locks down the back.
uv_piece("Hair scalp cap", (0.82,0.035,1.79), (0.19,0.17,0.20), hairmat)
def hair_curve(name, points, bevel=0.025):
    c=bpy.data.curves.new(name, "CURVE"); c.dimensions="3D"; c.bevel_depth=bevel; c.bevel_resolution=4
    s=c.splines.new("BEZIER"); s.bezier_points.add(len(points)-1)
    for p,co in zip(s.bezier_points,points):
        p.co=co; p.handle_left_type="AUTO"; p.handle_right_type="AUTO"
    o=bpy.data.objects.new(name,c); bpy.context.collection.objects.link(o); o.data.materials.append(hairmat)
    o.parent=female; o.matrix_parent_inverse=female.matrix_world.inverted()
    return o
for i in range(9):
    xx=0.82+(i-4)*0.027
    hair_curve("Long braided hair lock %02d"%i, [(xx,-0.015,1.91),(xx+0.015,0.07,1.78),(xx+0.025,0.12,1.58),(xx+0.01,0.12,1.40)], 0.018)
# Hairline fringe and small rose makeup accents, positioned subtly in front of face.
for i in range(5):
    xx=0.82+(i-2)*0.055
    hair_curve("Curled fringe %02d"%i, [(xx,-0.12,1.91),(xx+0.018,-0.18,1.86),(xx+0.01,-0.19,1.81)], 0.014)

# Studio ground and camera.
floor_mat=material("Studio charcoal",(0.018,0.025,0.04))
bpy.ops.mesh.primitive_plane_add(size=200, location=(0,0,-0.02))
bpy.context.object.name="Studio floor"; bpy.context.object.data.materials.append(floor_mat)
def point(obj,target):
    obj.rotation_euler=(Vector(target)-obj.location).to_track_quat("-Z","Y").to_euler()
bpy.ops.object.camera_add(location=(2.4,-9.8,2.65))
camera=bpy.context.object; camera.data.lens=55; point(camera,(0,0,0.98))
scene=bpy.context.scene; scene.camera=camera
def area(name,loc,power,color,size):
    bpy.ops.object.light_add(type="AREA",location=loc); l=bpy.context.object
    l.name=name; l.data.energy=power; l.data.color=color; l.data.shape="DISK"; l.data.size=size; point(l,(0,0,1))
area("Large soft key",(4,-4,5),1050,(1,.78,.62),4)
area("Cool fill",(-4,-2,2.8),700,(.48,.65,1),3.5)
area("Warm rim",(1.5,3.5,4),1100,(1,.18,.10),2.5)
scene.render.engine="BLENDER_EEVEE_NEXT"; scene.eevee.taa_render_samples=64
scene.render.resolution_x=1600; scene.render.resolution_y=1200; scene.render.resolution_percentage=100
scene.render.image_settings.file_format="PNG"; scene.render.film_transparent=False
scene.world.color=(.025,.03,.045); scene.view_settings.view_transform="AgX"
scene.render.filepath=os.path.join(ROOT,"riders-preview.png")
bpy.ops.wm.save_as_mainfile(filepath=os.path.join(ROOT,"riders.blend"))
bpy.ops.render.render(write_still=True)
# Export female body, rig and visual outfit assets together for later Godot integration.
bpy.ops.object.select_all(action="DESELECT")
for obj in [female]+list(female.children_recursive):
    obj.select_set(True)
for obj in bpy.context.scene.objects:
    if obj.parent==female or obj.name.startswith(("Female suit","Jacket","White chest","Protective","Shoulder","Racing sleeve","Glove","Armored","Red thigh","Knee","Racing boot","Boot red","Hair","Long braided","Curled")):
        obj.select_set(True)
bpy.context.view_layer.objects.active=female
bpy.ops.export_scene.fbx(filepath=os.path.join(ROOT,"rider-female.fbx"),use_selection=True,add_leaf_bones=False,bake_anim=False,path_mode="COPY")
print("DUAL RIDERS RENDER AND FEMALE FBX EXPORT COMPLETE")
