import { world, system, CommandPermissionLevel, CustomCommandParamType } from "@minecraft/server";

const COMBAT_DURATION_MS = 5 * 60 * 1000;
const ZONES_KEY = "pvpmanager_zones";

const pvpRequests = new Map();
const openRequests = new Map();

function isInAnyPvpZone(dimension, location) {
    const rawZones = world.getDynamicProperty(ZONES_KEY);
    if (!rawZones) return false;
    let zones = [];
    try {
        zones = JSON.parse(rawZones);
    } catch(e) {}

    for (const zone of zones) {
        if (zone.dimension !== dimension.id) continue;

        const minX = Math.min(zone.p1.x, zone.p2.x);
        const maxX = Math.max(zone.p1.x, zone.p2.x);
        const minY = Math.min(zone.p1.y, zone.p2.y);
        const maxY = Math.max(zone.p1.y, zone.p2.y);
        const minZ = Math.min(zone.p1.z, zone.p2.z);
        const maxZ = Math.max(zone.p1.z, zone.p2.z);

        if (
            location.x >= minX && location.x <= maxX &&
            location.y >= minY && location.y <= maxY &&
            location.z >= minZ && location.z <= maxZ
        ) {
            return true;
        }
    }
    return false;
}

function inCombatWith(player, target) {
    let raw = player.getDynamicProperty(`pvp_with_${target.id}`);
    return raw && Date.now() < parseInt(raw);
}

function setCombatWith(player, target) {
    let expiry = String(Date.now() + COMBAT_DURATION_MS);
    player.setDynamicProperty(`pvp_with_${target.id}`, expiry);
    target.setDynamicProperty(`pvp_with_${player.id}`, expiry);
}

world.beforeEvents.entityHurt.subscribe((ev) => {

    if (world.getDynamicProperty("pvp_addon_disabled")) return;

    const victim = ev.hurtEntity || ev.entity;
    const attacker = ev.damageSource.damagingEntity;

    if (attacker && attacker.typeId === "minecraft:player" && victim && victim.typeId === "minecraft:player") {
        let inPvpZone = isInAnyPvpZone(victim.dimension, victim.location) && isInAnyPvpZone(attacker.dimension, attacker.location);
        let mutualCombat = inCombatWith(victim, attacker);

        if (inPvpZone || mutualCombat) {

            setCombatWith(victim, attacker);
        } else {
            ev.cancel = true;

            try { victim.extinguishFire(false); } catch(e) {}
            system.runTimeout(() => { try { victim.extinguishFire(false); } catch(e) {} }, 3);
        }
    }
});

system.runInterval(() => {
    for (const player of world.getAllPlayers()) {
        try {
            const propIds = player.getDynamicPropertyIds();
            for (const prop of propIds) {
                if (prop.startsWith("pvp_with_")) {
                    const raw = player.getDynamicProperty(prop);
                    if (raw) {
                        const expiry = parseInt(raw);
                        if (Date.now() > expiry) {

                            player.setDynamicProperty(prop, undefined);

                            const targetId = prop.substring("pvp_with_".length);
                            const targetPlayer = world.getAllPlayers().find(p => p.id === targetId);
                            const targetName = targetPlayer ? targetPlayer.name : "a player";

                            player.sendMessage(`§aYou are no longer in combat with ${targetName}.`);
                        }
                    }
                }
            }
        } catch(e) {}
    }
}, 20);

system.beforeEvents.startup.subscribe((init) => {
    const registry = init.customCommandRegistry;

    registry.registerCommand(
        {
            aliases: ["pvp"],
            cheatsRequired: false,
            name: "pvpmanager:pvp",
            description: "Request a PVP duel with another player",
            permissionLevel: CommandPermissionLevel.Any,
            optionalParameters: [
                { name: "targetName", type: CustomCommandParamType.String },
                { name: "extra", type: CustomCommandParamType.String }
            ]
        },
        (origin, targetName) => {
            const sourcePlayer = origin.sourceEntity;
            if (!sourcePlayer || sourcePlayer.typeId !== "minecraft:player") return;

            system.run(() => {
                if (!targetName) {

                    const expiry = Date.now() + 60 * 1000;
                    openRequests.set(sourcePlayer.name, { expiry, participants: [sourcePlayer] });
                    world.sendMessage(`§a[PVP] ${sourcePlayer.name} has opened a Free-For-All request! Type /pvp_accept ${sourcePlayer.name} to join it!`);
                    return;
                }

                let targetPlayer = null;
                for (const p of world.getAllPlayers()) {
                    if (p.name === targetName || p.name.toLowerCase() === targetName.toLowerCase()) {
                        targetPlayer = p;
                        break;
                    }
                }

                if (!targetPlayer) {
                    sourcePlayer.sendMessage(`§cPlayer ${targetName} not found.`);
                    return;
                }

                if (targetPlayer === sourcePlayer) {
                    sourcePlayer.sendMessage("§cYou cannot challenge yourself.");
                    return;
                }

                pvpRequests.set(targetPlayer.name, sourcePlayer.name);
                sourcePlayer.sendMessage(`§eRequest sent to ${targetPlayer.name}! They have 60 seconds to accept.`);
                targetPlayer.sendMessage(`§eYou received a PVP request from ${sourcePlayer.name}! Type /pvp_accept to accept it and start combat.`);

                system.runTimeout(() => {
                    if (pvpRequests.get(targetPlayer.name) === sourcePlayer.name) {
                        pvpRequests.delete(targetPlayer.name);
                        sourcePlayer.sendMessage(`§cYour PVP request to ${targetPlayer.name} has expired.`);
                    }
                }, 20 * 60);
            });
        }
    );

    registry.registerCommand(
        {
            aliases: ["pvp_accept"],
            cheatsRequired: false,
            name: "pvpmanager:pvp_accept",
            description: "Accept a pending PVP request",
            permissionLevel: CommandPermissionLevel.Any,
            optionalParameters: [
                { name: "hostName", type: CustomCommandParamType.String }
            ]
        },
        (origin, hostName) => {
            const player = origin.sourceEntity;
            if (!player || player.typeId !== "minecraft:player") return;

            system.run(() => {

                if (hostName) {
                    const openReq = openRequests.get(hostName);
                    if (openReq) {
                        if (Date.now() < openReq.expiry) {
                            for (let p of openReq.participants) {
                                if (p.id !== player.id) {
                                    setCombatWith(player, p);
                                }
                            }
                            openReq.participants.push(player);
                            world.sendMessage(`§a[PVP] ${player.name} joined ${hostName}'s open PVP request!`);
                            return;
                        } else {
                            openRequests.delete(hostName); 
                        }
                    }
                }

                const requesterName = pvpRequests.get(player.name);
                if (!requesterName) {
                    player.sendMessage("§cYou have no pending PVP requests.");
                    return;
                }

                let sourcePlayer = null;
                for (const p of world.getAllPlayers()) {
                    if (p.name === requesterName) {
                        sourcePlayer = p;
                        break;
                    }
                }

                if (!sourcePlayer) {
                    player.sendMessage("§cThe player who requested PVP is no longer online.");
                    pvpRequests.delete(player.name);
                    return;
                }

                pvpRequests.delete(player.name);
                setCombatWith(sourcePlayer, player);
                sourcePlayer.sendMessage(`§aPVP request accepted! You are now in combat with ${player.name}.`);
                player.sendMessage(`§aPVP request accepted! You are now in combat with ${sourcePlayer.name}.`);
            });
        }
    );

    registry.registerCommand(
        {
            aliases: ["pvpzone_add"],
            cheatsRequired: false,
            name: "pvpmanager:zone_add",
            description: "Add a PVP zone (Admin Only)",
            permissionLevel: CommandPermissionLevel.GameDirectors,
            optionalParameters: [
                { name: "name", type: CustomCommandParamType.String },
                { name: "p1", type: CustomCommandParamType.Location },
                { name: "p2", type: CustomCommandParamType.Location }
            ]
        },
        (origin, name, p1, p2) => {
            const player = origin.sourceEntity;
            if (!player || player.typeId !== "minecraft:player") return;

            system.run(() => {
                if (!name || !p1 || !p2) {
                    player.sendMessage("§cUsage: /pvpzone_add <name> <x1> <y1> <z1> <x2> <y2> <z2>");
                    return;
                }

                try {
                    const x1 = p1.x;
                    const y1 = p1.y;
                    const z1 = p1.z;
                    const x2 = p2.x;
                    const y2 = p2.y;
                    const z2 = p2.z;

                    let rawZones = world.getDynamicProperty(ZONES_KEY);
                    let zones = rawZones ? JSON.parse(rawZones) : [];

                    zones = zones.filter(z => z.name !== name);

                    zones.push({
                        name: name,
                        dimension: player.dimension.id,
                        p1: { x: x1, y: y1, z: z1 },
                        p2: { x: x2, y: y2, z: z2 }
                    });

                    world.setDynamicProperty(ZONES_KEY, JSON.stringify(zones));
                    player.sendMessage(`§aSuccessfully added zone '${name}'.`);
                } catch(e) {
                    player.sendMessage("§cError parsing coordinates: " + e.message);
                }
            });
        }
    );

    registry.registerCommand(
        {
            aliases: ["pvpzone_remove"],
            cheatsRequired: false,
            name: "pvpmanager:zone_remove",
            description: "Remove a PVP zone (Admin Only)",
            permissionLevel: CommandPermissionLevel.GameDirectors,
            optionalParameters: [
                { name: "name", type: CustomCommandParamType.String }
            ]
        },
        (origin, name) => {
            const player = origin.sourceEntity;
            if (!player || player.typeId !== "minecraft:player") return;

            system.run(() => {
                if (!name) {
                    player.sendMessage("§cUsage: /pvpzone_remove <name>");
                    return;
                }

                let rawZones = world.getDynamicProperty(ZONES_KEY);
                let zones = rawZones ? JSON.parse(rawZones) : [];

                const initialLength = zones.length;
                zones = zones.filter(z => z.name !== name);

                if (zones.length < initialLength) {
                    world.setDynamicProperty(ZONES_KEY, JSON.stringify(zones));
                    player.sendMessage(`§aSuccessfully removed zone '${name}'.`);
                } else {
                    player.sendMessage(`§cZone '${name}' not found.`);
                }
            });
        }
    );

    registry.registerCommand(
        {
            aliases: ["pvpzone_list"],
            cheatsRequired: false,
            name: "pvpmanager:zone_list",
            description: "List all PVP zones",
            permissionLevel: CommandPermissionLevel.GameDirectors
        },
        (origin) => {
            const player = origin.sourceEntity;
            if (!player || player.typeId !== "minecraft:player") return;

            system.run(() => {
                let rawZones = world.getDynamicProperty(ZONES_KEY);
                let zones = rawZones ? JSON.parse(rawZones) : [];

                if (zones.length === 0) {
                    player.sendMessage("§eNo PVP zones exist.");
                    return;
                }

                player.sendMessage("§6--- PVP Zones ---");
                for (const zone of zones) {
                    player.sendMessage(`§e- ${zone.name} §7(${Math.round(zone.p1.x)},${Math.round(zone.p1.y)},${Math.round(zone.p1.z)} to ${Math.round(zone.p2.x)},${Math.round(zone.p2.y)},${Math.round(zone.p2.z)}) [${zone.dimension.split(":")[1]}]`);
                }
            });
        }
    );

    registry.registerCommand(
        {
            aliases: ["pvptoggle"],
            cheatsRequired: false,
            name: "pvpmanager:toggle",
            description: "Toggle the PVP manager addon globally (Admin Only)",
            permissionLevel: CommandPermissionLevel.GameDirectors
        },
        (origin) => {
            const player = origin.sourceEntity;
            if (!player || player.typeId !== "minecraft:player") return;

            system.run(() => {
                let isDisabled = world.getDynamicProperty("pvp_addon_disabled");
                world.setDynamicProperty("pvp_addon_disabled", !isDisabled);
                player.sendMessage(`§ePVP Manager Addon is now ${!isDisabled ? '§cDISABLED (Vanilla PVP allowed)' : '§aENABLED (Addon rules apply)'}.`);
            });
        }
    );
});
