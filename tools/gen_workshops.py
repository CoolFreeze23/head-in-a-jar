"""Small, silent vanilla recipe discoveries. The item IDs below are alternatives, not a shopping list."""

# The chair, first medical and staff tools, Synapse Chip, plating and Gantry stay on the first steel route.
# Each workshop must have an entrance that does not depend on any of its own rewards.
WORKSHOPS = {
    'care': (
        'life_support_jar compact_life_support_jar reduced_jar reinforced_life_support_jar executive_life_support_jar',
        'life_support_cradle compact_life_support_jar life_support_jar_from_compact life_support_jar_from_reduced '
        'reinforced_life_support_jar relay_mast saline_mixer saline_recycler'),
    'recovery': ('separation_chair life_support_cradle', 'body_locker body_printer embalming_fluid charging_dock'),
    'facilities': ('saline_recycler compact_life_support_jar reduced_jar', 'downsizing_tank'),
    'executive': ('reinforced_life_support_jar', 'executive_life_support_jar'),
    'payroll': (
        'staff_lanyard time_clock',
        'clipboard hard_hat safety_placard supervisors_whistle treadmill secondment_collar'),
    'samples': (
        'syringe precision_syringe',
        'centrifuge injection_rig precision_syringe oil_tap marrow_drill ecto_trap leech_jar'),
    'lab': (
        'centrifuge plasma_vial dna_sequencer',
        'dna_sequencer gene_splicer bio_gel gene_wash plasma_pellet leviathan_needle'),
    'heads': (
        'surgical_saw jarred_head',
        'employee_mount replacement_blade nutrient_broth_bucket cerebral_array neural_socket turret_pedestal board_room_core'),
    'engineering': ('synapse_chip', 'relay_goggles_mk2 telekinesis neural_lace signal_jammer'),
    'electrics': ('galvanic_pile', 'leyden_jar tesla_node emp_grenade'),
    'mast': ('relay_mast', 'relay_mast_mk2'),
    'optics': ('relay_goggles_mk2', 'relay_goggles_mk3'),
    'quantum': ('relay_goggles_mk3', 'quantum_knot'),
    'entanglement': ('quantum_knot', 'entangled_pair quantum_goggles'),
    # A placed Gantry gives every frame, locomotion, core, and starter equipment. The first frame
    # opens tools and the first power core opens electronics. The two criteria can arrive in either order.
    'core': (
        'mecha_galvanic_stack mecha_combustion_kernel mecha_bio_reactor_core mecha_capacitor_bank mecha_fusion_bottle',
        'mecha_battery_rack mecha_bio_integration_port mecha_bio_scanner mecha_coolant_loop mecha_energy_shield '
        'mecha_fire_suppression mecha_hemo_syringe mecha_life_support_recycler mecha_medical_injector '
        'mecha_night_optics mecha_ore_scanner mecha_rocket_pack mecha_signal_booster mecha_solar_skin '
        'mecha_stealth_field mecha_target_lock mecha_thermal_imaging mecha_tractor_beam'),
    'outfitting': (
        'hopper_frame wheelhouse_frame skitter_frame chimera_frame bulwark_frame kite_frame colossus_frame executive_frame',
        'mecha_anchor_clamps mecha_aqua_fins mecha_arc_cannon mecha_chainsaw mecha_drill mecha_ender_satchel '
        'mecha_excavator_scoop mecha_flamethrower mecha_glider_wings mecha_grapple_hook mecha_harvester mecha_jump_jets '
        'mecha_missile_pod mecha_passenger_pod mecha_plasma_lance mecha_reactive_armour mecha_riot_shield '
        'mecha_rivet_gun mecha_smoke_mortar mecha_spring_heels mecha_sprint_servos mecha_tesla_coil '
        'mecha_thorn_plating mecha_welding_torch mecha_workbench'),
}


def run(write):
    seen = set()
    for key, (inputs, outputs) in WORKSHOPS.items():
        assert not seen.intersection(outputs.split()), key
        seen.update(outputs.split())
        criteria = {'found': {'trigger': 'minecraft:inventory_changed', 'conditions': {
            'items': [{'items': ['headinajar:' + name for name in inputs.split()]}]}}}
        if key in ('outfitting', 'core'):
            criteria['placed'] = {'trigger': 'minecraft:placed_block', 'conditions': {'location': [
                {'condition': 'minecraft:location_check', 'predicate': {'block': {'blocks': 'headinajar:assembly_gantry'}}}]}}
        discovery = {'criteria': criteria, 'rewards': {'recipes': ['headinajar:' + name for name in outputs.split()]}}
        if 'placed' in criteria:
            criteria['opened'] = {'trigger': 'headinajar:event', 'conditions': {'event': 'gantry_access'}}
            discovery['requirements'] = [['found'], ['placed', 'opened']]
        write('data/headinajar/advancement/workshop/' + key + '.json', discovery)
