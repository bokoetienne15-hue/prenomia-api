extends Node3D

# Prototype 3D du pilote ASTRA : personnage construit en meshes 3D,
# avec articulations hiérarchiques et cycle d'animation procédural.
var clock := 0.0
var body_root: Node3D
var left_arm: Node3D
var right_arm: Node3D
var left_leg: Node3D
var right_leg: Node3D
var torso: Node3D

func _ready() -> void:
	_build_stage()
	_build_rider()
	_capture_preview.call_deferred()

func _process(delta: float) -> void:
	clock += delta
	var swing := sin(clock * 5.0) * 0.48
	if left_arm:
		left_arm.rotation.x = -swing * 0.48
		right_arm.rotation.x = swing * 0.48
	if left_leg:
		left_leg.rotation.x = swing
		right_leg.rotation.x = -swing
	if torso:
		torso.rotation.z = sin(clock * 2.5) * 0.018

func _mat(color: Color, metallic: float = 0.0, roughness: float = 0.72) -> StandardMaterial3D:
	var m := StandardMaterial3D.new()
	m.albedo_color = color
	m.metallic = metallic
	m.roughness = roughness
	return m

func _mesh(parent: Node3D, node_name: String, mesh: Mesh, material: Material, pos: Vector3, scl: Vector3 = Vector3.ONE, rot: Vector3 = Vector3.ZERO) -> MeshInstance3D:
	var n := MeshInstance3D.new()
	n.name = node_name
	n.mesh = mesh
	n.material_override = material
	n.position = pos
	n.scale = scl
	n.rotation = rot
	parent.add_child(n)
	return n

func _capsule(parent: Node3D, node_name: String, radius: float, height: float, material: Material, pos: Vector3, scl: Vector3 = Vector3.ONE) -> MeshInstance3D:
	var shape := CapsuleMesh.new()
	shape.radius = radius
	shape.height = height
	return _mesh(parent, node_name, shape, material, pos, scl)

func _sphere(parent: Node3D, node_name: String, radius: float, material: Material, pos: Vector3, scl: Vector3 = Vector3.ONE) -> MeshInstance3D:
	var shape := SphereMesh.new()
	shape.radius = radius
	shape.height = radius * 2.0
	shape.radial_segments = 24
	shape.rings = 16
	return _mesh(parent, node_name, shape, material, pos, scl)

func _cylinder(parent: Node3D, node_name: String, radius: float, height: float, material: Material, pos: Vector3, rot: Vector3 = Vector3.ZERO) -> MeshInstance3D:
	var shape := CylinderMesh.new()
	shape.top_radius = radius
	shape.bottom_radius = radius
	shape.height = height
	shape.radial_segments = 20
	return _mesh(parent, node_name, shape, material, pos, Vector3.ONE, rot)

func _build_stage() -> void:
	var world := WorldEnvironment.new()
	var env := Environment.new()
	env.background_mode = Environment.BG_SKY
	env.sky = Sky.new()
	var sky_mat := ProceduralSkyMaterial.new()
	sky_mat.sky_top_color = Color(0.055, 0.09, 0.16)
	sky_mat.sky_horizon_color = Color(0.32, 0.39, 0.48)
	sky_mat.ground_bottom_color = Color(0.035, 0.04, 0.055)
	sky_mat.ground_horizon_color = Color(0.16, 0.18, 0.21)
	env.sky.sky_material = sky_mat
	env.ambient_light_source = Environment.AMBIENT_SOURCE_COLOR
	env.ambient_light_color = Color(0.48, 0.54, 0.68)
	env.ambient_light_energy = 0.65
	world.environment = env
	add_child(world)

	var floor_mesh := PlaneMesh.new()
	floor_mesh.size = Vector2(30, 30)
	_mesh(self, "StudioFloor", floor_mesh, _mat(Color(0.075, 0.085, 0.105), 0.18), Vector3(0, -0.055, 0))

	var key := DirectionalLight3D.new()
	key.rotation_degrees = Vector3(-42, -28, 0)
	key.light_energy = 1.45
	key.shadow_enabled = true
	add_child(key)
	var fill := OmniLight3D.new()
	fill.position = Vector3(-3, 3, 2)
	fill.light_color = Color(0.42, 0.62, 1.0)
	fill.light_energy = 1.0
	fill.omni_range = 9
	add_child(fill)
	var rim := OmniLight3D.new()
	rim.position = Vector3(2.5, 3.2, -2.5)
	rim.light_color = Color(1.0, 0.22, 0.12)
	rim.light_energy = 1.5
	rim.omni_range = 8
	add_child(rim)

	var camera := Camera3D.new()
	camera.position = Vector3(0, 1.65, 5.7)
	camera.fov = 38
	camera.look_at(Vector3(0, 1.0, 0), Vector3.UP)
	camera.current = true
	add_child(camera)

func _build_rider() -> void:
	var skin := _mat(Color(0.30, 0.16, 0.105), 0.0, 0.82)
	var skin_light := _mat(Color(0.40, 0.23, 0.16), 0.0, 0.78)
	var red := _mat(Color(0.72, 0.035, 0.055), 0.12, 0.38)
	var red_light := _mat(Color(0.92, 0.075, 0.085), 0.08, 0.34)
	var black := _mat(Color(0.025, 0.032, 0.045), 0.12, 0.48)
	var charcoal := _mat(Color(0.085, 0.095, 0.115), 0.08, 0.56)
	var white := _mat(Color(0.86, 0.89, 0.92), 0.08, 0.34)
	var gold := _mat(Color(0.72, 0.43, 0.12), 0.72, 0.28)

	body_root = Node3D.new()
	body_root.name = "Rider_3D"
	add_child(body_root)

	# Boots and articulated legs
	left_leg = Node3D.new()
	left_leg.name = "LeftLeg_Hip"
	left_leg.position = Vector3(-0.19, 0.91, 0)
	body_root.add_child(left_leg)
	_capsule(left_leg, "LeftThigh_RacingPants", 0.115, 0.58, black, Vector3(0, -0.29, 0))
	_capsule(left_leg, "LeftKneeArmor", 0.105, 0.20, red, Vector3(0, -0.54, -0.025))
	_capsule(left_leg, "LeftShin", 0.085, 0.48, charcoal, Vector3(0, -0.78, 0))
	_capsule(left_leg, "LeftBoot", 0.105, 0.30, black, Vector3(0, -1.08, 0.035), Vector3(1.0, 0.78, 1.35))
	_capsule(left_leg, "LeftBootToe", 0.085, 0.18, black, Vector3(0, -1.17, 0.12), Vector3(1.0, 0.7, 1.4))

	right_leg = Node3D.new()
	right_leg.name = "RightLeg_Hip"
	right_leg.position = Vector3(0.19, 0.91, 0)
	body_root.add_child(right_leg)
	_capsule(right_leg, "RightThigh_RacingPants", 0.115, 0.58, black, Vector3(0, -0.29, 0))
	_capsule(right_leg, "RightKneeArmor", 0.105, 0.20, red, Vector3(0, -0.54, -0.025))
	_capsule(right_leg, "RightShin", 0.085, 0.48, charcoal, Vector3(0, -0.78, 0))
	_capsule(right_leg, "RightBoot", 0.105, 0.30, black, Vector3(0, -1.08, 0.035), Vector3(1.0, 0.78, 1.35))
	_capsule(right_leg, "RightBootToe", 0.085, 0.18, black, Vector3(0, -1.17, 0.12), Vector3(1.0, 0.7, 1.4))

	# Pelvis, torso and layered racing suit
	_capsule(body_root, "Pelvis_Armor", 0.235, 0.34, black, Vector3(0, 0.91, 0), Vector3(1.0, 0.82, 0.82))
	torso = Node3D.new()
	torso.name = "Torso_Chest"
	torso.position = Vector3(0, 1.40, 0)
	body_root.add_child(torso)
	_capsule(torso, "RacingSuit_Torso", 0.285, 0.78, red, Vector3(0, 0, 0), Vector3(1.0, 1.0, 0.76))
	_capsule(torso, "Chest_ProtectivePanel", 0.205, 0.43, charcoal, Vector3(0, 0.055, 0.205), Vector3(1.0, 1.0, 0.35))
	_mesh(torso, "Chest_WhiteStripe", _box(Vector3(0.11, 0.48, 0.025)), white, Vector3(0, 0.03, 0.315))
	_capsule(torso, "Neck", 0.075, 0.18, skin, Vector3(0, 0.43, 0))

	# Arms with shoulder, forearm, glove and shoulder armor
	left_arm = _make_arm(torso, "LeftArm", -1.0, skin, red, red_light, black, white)
	right_arm = _make_arm(torso, "RightArm", 1.0, skin, red, red_light, black, white)

	# Head, ears, facial structure and short dark hair
	var head := Node3D.new()
	head.name = "Head"
	head.position = Vector3(0, 0.62, 0)
	torso.add_child(head)
	_sphere(head, "Face", 0.155, skin, Vector3(0, 0, 0), Vector3(0.88, 1.12, 0.88))
	_sphere(head, "HairCap", 0.158, black, Vector3(0, 0.105, -0.018), Vector3(1.0, 0.55, 1.0))
	_sphere(head, "LeftEar", 0.038, skin_light, Vector3(-0.145, -0.005, 0))
	_sphere(head, "RightEar", 0.038, skin_light, Vector3(0.145, -0.005, 0))
	_sphere(head, "LeftEye", 0.018, black, Vector3(-0.052, 0.025, 0.133), Vector3(1.0, 0.7, 0.45))
	_sphere(head, "RightEye", 0.018, black, Vector3(0.052, 0.025, 0.133), Vector3(1.0, 0.7, 0.45))
	_sphere(head, "Nose", 0.025, skin_light, Vector3(0, -0.025, 0.15), Vector3(0.75, 1.0, 0.8))
	_capsule(head, "Jawline", 0.075, 0.10, skin, Vector3(0, -0.085, 0.025), Vector3(1.0, 0.55, 0.9))

	# Small suit details: shoulder badges, belt and reflective accents
	_cylinder(body_root, "WaistBelt", 0.205, 0.055, gold, Vector3(0, 0.98, 0))
	_sphere(torso, "LeftShoulderBadge", 0.09, white, Vector3(-0.27, 0.28, 0), Vector3(1.0, 0.72, 0.65))
	_sphere(torso, "RightShoulderBadge", 0.09, white, Vector3(0.27, 0.28, 0), Vector3(1.0, 0.72, 0.65))

func _make_arm(parent: Node3D, side_name: String, side: float, skin: Material, red: Material, red_light: Material, black: Material, white: Material) -> Node3D:
	var pivot := Node3D.new()
	pivot.name = side_name + "_Shoulder"
	pivot.position = Vector3(0.29 * side, 0.28, 0)
	parent.add_child(pivot)
	_capsule(pivot, side_name + "_UpperSleeve", 0.105, 0.43, red, Vector3(0, -0.22, 0), Vector3(1.0, 1.0, 0.9))
	_sphere(pivot, side_name + "_ShoulderArmor", 0.125, red_light, Vector3(0, -0.035, 0), Vector3(1.0, 0.8, 0.9))
	_capsule(pivot, side_name + "_Forearm", 0.082, 0.39, black, Vector3(0, -0.57, 0.015), Vector3(1.0, 1.0, 0.9))
	_capsule(pivot, side_name + "_ForearmStripe", 0.085, 0.12, white, Vector3(0, -0.48, 0.025), Vector3(1.0, 0.6, 0.9))
	_capsule(pivot, side_name + "_Glove", 0.085, 0.19, black, Vector3(0, -0.81, 0.035), Vector3(1.0, 0.75, 1.0))
	_sphere(pivot, side_name + "_KnuckleGuard", 0.07, red, Vector3(0, -0.82, 0.095))
	return pivot

func _box(size: Vector3) -> BoxMesh:
	var b := BoxMesh.new()
	b.size = size
	return b

func _capture_preview() -> void:
	# Screenshot réel du viewport Godot après rendu de la scène et de l'animation.
	await get_tree().create_timer(1.5).timeout
	var image := get_viewport().get_texture().get_image()
	var workspace := OS.get_environment("GITHUB_WORKSPACE")
	var output_path := workspace.path_join("game3d/rider-preview.png") if workspace != "" else "user://rider-preview.png"
	var error := image.save_png(output_path)
	if error != OK:
		push_error("Impossible d'enregistrer la capture Godot : %s" % error)
	else:
		print("Capture Godot enregistrée : ", output_path)
