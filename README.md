# Pepe's Mending

A mod full of silly patches for Minecraft 1.12.2, by Pepe. Developed mainly for the modpack we play.

## Patches

### AE2 Stuff Unofficial

- Fixes looking into blocks through the openings that resource packs such as ModernityExtra give the Advanced Inscriber.
- Makes the Advanced Inscriber face the player who places it. Wrenches can turn it. Its front always faced north before.

### AE2 Unofficial Extended Life

- Fixes counts being drawn twice, small and large, in pattern terminals, ME interfaces and other screens when Arcane Archives is installed.

### AE2UEL Wireless Universal Terminal

- Fixes an error when adding a terminal to an empty universal terminal in a crafting grid.

### AgriCraft

- Fixes missing seed and crop textures for Ars Magica 2's plants.

### Aoyama's Modern Font

- Speeds up drawing text.
- Fixes short freezes when characters, above all Japanese ones, show up for the first time.

### Aqua Acrobatics

- Keeps Aqua Acrobatics from reloading all resources at startup, making every launch faster.

### Arcane Archives

- Fixes over a thousand errors in the log at every launch.

### Ars Magica 2

- Fixes burnout never recovering after touching liquid essence at magic level 0, which kept draining hunger.
- Fixes the Bound Bow, which couldn't shoot.
- Fixes enchanted armor turning into purple shapes in the armor display on the left side of the screen.
- Fixes sides of the Magician's Workbench and the Inscription Table vanishing next to other blocks.

### Astral Sorcery

- Keeps textures from being loaded twice at startup, making every launch faster.

### Baubley Heart Canisters

- Fixes the advancements from the Green Heart on, which were missing.

### BetterNether

- Fixes the Chest of Drawers deleting its items when broken.
- Fixes light gray quartz glass, plain and framed, which couldn't be crafted.

### Blood Magic

- Fixes a crash when shift-clicking in the window of an item routing node with a full inventory.

### Blood Smeltery

- Fixes crafting demon will from a bucket, which also took buckets of other fluids and always gave raw will.

### BogoSorter

- Fixes the hotbar auto-refill duplicating SlashBlade's blades and deleting spare ones.

### Botania

- Fixes the sashes and some rings, pendants and amulets, which couldn't be put on with a right-click on dedicated servers.
- Fixes pylons, items, water and stained glass that disappeared when seen through the portal to Alfheim.

### Botanic Additions

- Fixes JEI/HEI freezing when opening the Mana Tesseract recipe.

### BuildCraft

- Loads the pages of the guide book when it is first opened instead of at startup, making every launch faster.
- Lists the items of the recipe for hollow facades when the guide book is first opened instead of at startup, freeing about 90 MB of memory.
- Fixes the JEI/HEI recipes for heating water and cooling lava, which were missing.

### Carry On

- Fixes players carrying away Mekanism's machines that they have no access to.

### Celeritas

- Speeds up finding the entities to draw, making every frame faster.

### Cleanroom

- Speeds up finding and loading mod classes, making every launch faster.
- Keeps Galacticraft, Fluidlogged API and OpenComputers from needlessly reading thousands of classes at startup, making every launch faster.
- Keeps Java from copying the list of all files in signed mods for each of their classes, making every launch faster.
- Speeds up telling mods about everything that happens in the game, making servers with many mods and mobs faster.
- Fixes a crash at startup when something looks for a mod's class too early, like RFTools with CrankShaft installed.

### CloudWorks

- Speeds up converting the recipes of all machines at startup, making every launch faster.

### CodeChickenLib

- Uses the mod files that Forge keeps open instead of opening all of them again, making every launch faster.
- Fixes chunks staying in memory when they are unloaded without being saved. With Mystcraft, servers ran out of memory after a few hours.

### CoFH Core

- Fixes a crash when shift-clicking in the windows of Thermal Expansion's Terrain Smasher and Acquisition Apparatus.

### Crossbows Backport

- Fixes the missing loading sounds of crossbows with Quick Charge and one of the shooting sounds.

### Cyclic

- Fixes the Piston Scepter filling the server's log with errors.

### Dynamic Raw Ores

- Keeps textures and models from being loaded twice at startup, making every launch after the first one faster.

### Expanded Events

- Fixes enchanting on Cleanroom, which asked for 32767 lapis lazuli and didn't work.

### Extra Utilities 2

- Fixes an error when breaking a Creative Harvest block that doesn't imitate another block.
- Fixes machines getting stuck in Blood Magic's Sigil of Transposition on dedicated servers, and errors in the server's log at every start.

### Forge

- Keeps mod files open while the game loads instead of opening them again and again, making every launch faster.
- Fixes blocks at the edge of a newly generated chunk causing the next chunk to be generated as well.
- Speeds up autosaves by collecting the numbers of all blocks and items only once.

### Galacticraft

- Fixes the advancements for oil, the refinery and rocket fuel, which were missing with BuildCraft.
- Fixes the missing textures of double slabs when picking or looking at one.

### Had Enough Items

- Always starts HEI in the background, so the main menu shows sooner.
- Counts the pages of the item list once per change instead of twice per frame, making windows faster.
- Keeps the item list from reading image files again when turning pages and searching with LoliASM installed.

### HammerLib

- Fixes invisible copies of machines and other blocks staying behind and running until the next restart after placing them with Carry On. Mekanism's machines also got no power from IndustrialCraft 2 because of this.

### Ice and Fire: RotN Edition

- Halves the pause of the server when a dragon cave is generated.

### IndustrialCraft 2

- Fixes the Recycler's JEI/HEI page, which was empty.
- Fixes log spam while IC2 calculates the UU values of SlashBlade's blades.

### JourneyMap

- Keeps the themes from being unpacked again at every launch, making it faster.
- Updates the minimap behind open windows only as often as without them, making windows faster.
- Fixes log spam when mapping blocks that use CodeChickenLib models, such as Thermal Expansion machines.
- Fixes a crash when a window of ModularUI opens while one of JourneyMap's popups is open.

### LemonSkin

- Fixes the hunger and saturation icons covering the name of the mod in the tooltips of backpacks and other windows made with ModularUI.

### LoliASM

- Compresses animated textures and those that mods make themselves once they are on the graphics card, freeing over 100 MB of memory on clients.
- Fixes sudden disconnects when several players see the same item, such as a spell of Ars Magica 2. They happened with `delayItemStackCapabilityInit`, which is on by default.

### MalisisDoors

- Fixes a crash when right-clicking a broken force field.
- Fixes force fields and rusty hatches for everyone but the player who placed them. Until they rejoined, others saw only the first block of a force field and could not pass through open ones.

### Mekanism CE Unofficial

- Speeds up loading QIO Processing's recipes at startup, making every launch faster.
- Loads only the used part of the huge screen texture of the Large Solar Neutron Activator, making every launch faster and saving 256 MB of video memory.
- Fixes the contents of pipes and cables disappearing near the edges of the screen.
- Checks less often which pipes, cables and Thermal Evaporation Plants the player can see into, making every frame faster near many of them.
- Speeds up drawing the contents of pipes and cables.
- Fixes machines duplicating the items they eject.
- Fixes machines, such as the Organic Farm Factories, taking items from pipes only now and then.
- Fixes items from the AE Crafting Upgrade and QIO Processing being split over all slots of factories that have sorting turned off. Recipes that need several of an item, such as those of Stamping Factories, often never started because of this.
- Fixes newly placed factories showing up as Smelting Factories to players without access until they rejoined.
- Fixes the missing sounds of several machines and factories, such as the Organic Farm Factories and the CNC Rolling Machine.

### Mekanism Energistics

- Fixes powered gas buses and interfaces showing up as purple and black cubes.

### MekanismCEu AE Upgrade

- Fixes only the owner being able to change a machine's recipe settings, regardless of its security mode.

### Minecraft

- Speeds up sending block and item textures to the graphics card, making every launch and resource reload faster. Turned off when OptiFine is installed.
- Speeds up loading all other textures, such as those of windows and effects. Turned off when OptiFine is installed.
- Speeds up drawing particles and skips those that are not on the screen, making places with many of them faster.
- Speeds up saving and unloading chunks when many blocks wait for an update, making exploring smoother.
- Keeps the contents of pipes and machines from swaying away from their blocks when a mod shifts the view while drawing. The log then says what did it.
- Fixes flat parts of machines flickering next to skulls, Energy Cubes and other blocks that change how everything after them is drawn, such as the rack of the Chemical Laboratory of Techguns.
- Restores small methods that only the client has but that mods also use on the server. This fixes items, mobs and commands of Ars Magica 2, Blood Magic, Botania Applie, CloudWorks, Compact Machines, Cyclic, Galacticraft, MFFS, Raids Backport and The One Probe on dedicated servers.
- Fixes errors when completing commands of CoFH Core, CodeChickenLib, Galacticraft, MalisisCore and Mystcraft with Tab.
- Fixes the server freezing with Valkyrien Skies when the position of an entity is broken.
- Fixes sounds of Extra Biome Travels, Mutant Creatures and other mods that caused errors instead of playing on dedicated servers.
- Fixes 181 names from Minecraft and 36 mods that showed up as raw text such as `entity.BladeStand.name`, in English and Japanese.

### ModularUI

- Fixes the name of the mod being shown twice in the tooltips of backpacks and other windows made with ModularUI, if another mod such as Celeritas Extra adds it too.
- Fixes Thaumcraft's aspects being plain colored squares in the tooltips of backpacks and other windows made with ModularUI.
- Fixes the aspects and other icons covering the text of these tooltips when a line below them is wrapped.
- Fixes the longest line of these tooltips losing its last word to the next line with Aoyama's Modern Font.

### More MekaSuit Modules

- Fixes the Automatic Extinguish, Knockback Control, Execution and Percentage Damage Limit Unit, which couldn't be crafted.

### More Mystcraft

- Speeds up shaping the islands of ages, which also happens at startup, making every launch faster.

### More Planets

- Fixes a server crash when a beacon shines through tinted glass or Glowing Hardened Ice.
- Fixes the server freezing when anti-gravity blocks or Gravity Creep float up next to chunks that aren't loaded.
- Keeps the weather of two planets from being checked for every loaded chunk in all other dimensions, making the server faster.

### Mystcraft

- Speeds up drawing the symbol pages at startup, making every launch faster.
- Frees over 40 MB of memory on servers and in single player, and again for every loaded age.
- Stops the server from pausing for about 0.2 s at its start and while someone explores an age.
- Fixes the count of ores that Mystcraft does once per world in a hidden dimension. It could go on forever, so the blocks of an age never changed its stability.
- Fixes lakes in ages reaching into chunks that are not generated yet.

### Natural Pledge

- Fixes the Arrow of Ascension, which couldn't be crafted.
- Looks for sound sealing blocks only where some can be instead of checking 35,937 blocks for every sound, raising the FPS where many sounds play.

### Ocean API

- Fixes a crash when looking up the water color of an unregistered biome.

### Oceanic Expanse

- Draws its particles together instead of one by one, making places with many of them faster, for example around glow squids.
- Fixes an error on dedicated servers when using Bleak Mulch.
- Fixes server lag caused by turtles and crabs that spawn on beaches without a limit.
- Fixes the missing sound of a trident hitting a mob.

### OpenComputers Rescaled

- Fixes nanomachines disconnecting their player again and again.
- Fixes Relays and wireless cards, which couldn't connect to each other.
- Fixes 3D printers, which didn't take ink.
- Fixes robots, transposers and databases reporting that they moved or found nothing although they did.
- Fixes assemblers starting with parts that don't fit into the case.

### Pam's BreadCraft

- Fixes the missing textures of the Honey Cinnamon Cake after eating a slice.

### Pam's HarvestCraft

- Fixes seven recipes that couldn't be crafted, such as Lychee Tea, Garlic Steak and slicing a BBQ Chicken Pizza.

### Phantoms

- Fixes phantoms coming after half the time without sleep that is set in the config, and twice as often.
- Lets all players count as rested when enough of them slept to skip the night, also with Morpheus or Quark's improved sleeping, so phantoms don't come for those who stayed awake.

### Planar Artifice

- Fixes smelteries deleting their items when broken.

### Quantum Things

- Fixes the Time in a Bottle having no effect on Mekanism's machines while still using up its time.
- Fixes a crash when the Time in a Bottle is used on a machine of Railcraft's charge network.
- Fixes chat messages getting lost because of a Global Chat Detector.
- Fixes the divining rods for Illenium, Zyptorium, Setrorium and Solar Ore, which couldn't be crafted.

### Quark

- Keeps Quark from reloading all resources at startup, making every launch faster.
- Fixes dungeons often reaching into chunks that are not generated yet, which slowed down exploring.
- Fixes basalt, which couldn't be crafted from Biotite.
- Fixes blocks made from two slabs, such as Chiseled Sandstone, Purpur Pillars and Item Racks, which turned back into the block of the slabs.

### Raids Backport

- Fixes raids outside the Overworld being forgotten in every tick, which also slowed down the server.

### Railcraft

- Fixes a crash when right-clicking the Redstone Flux Loader or Unloader.
- Fixes the missing textures of the Force Track Emitter as an item.

### RFTools

- Fixes a crash when moving the Modifier or Filter Module with the number keys while its window is open.

### RiftLib

- Speeds up receiving chunks by looking for animated blocks only where some can be, making moving around smoother.
- Fixes a crash of dedicated servers when a block with particles, such as SquirrelTweaks' Rope Connector, is placed. The world crashed again whenever that block was loaded.

### RoughlyEnoughIDs

- Speeds up saving chunks.

### SlashBlade

- Fixes blade durability not showing correctly on the hotbar when Gnetum is installed.
- Fixes blades staying in the hand after they were dropped or broke while charging or attacking, for example when ExtraBotany's Guardian of Gaia knocks them out of the hand.
- Keeps Blast Edge from checking the rain for every living entity in every tick, making the server faster.

### Sound Physics Remixin

- Fixes short freezes every second and at every chunk border while playing. Only changed and new chunks are now copied for the sound effects instead of all chunks around the player.

### SquirrelTweaks

- Keeps headlights and Clearview Glass from asking all mods for their data at every draw call, making every frame faster.

### StellarCore

- Speeds up looking for missing textures with `ResourceExistStateCache`, making every launch and resource reload faster.
- Fixes numbers in saved data that are almost whole, such as a height of 63.99999999999999, being cut off to the next lower one.

### Techguns

- Fixes a client crash when a chunk with a Turret, Dungeon Scanner, Dungeon Generator, or Upgrade Bench is sent again.
- Fixes water and other fluids being gray in the tanks of the Chemical Laboratory, Reaction Chamber, Ore Drill and Metal Press.
- Fixes the missing reload sound of the Nether Blaster and two swinging sounds of the Shishkebap.

### Thaumic Augmentation

- Speeds up looking for warded blocks among all blocks that wait for an update, making the server faster while many liquids flow.

### TofuCraft Reload

- Fixes a crash when shift-clicking in the Salt Furnace.
- Fixes the eight dishes that are made with Soup Stock (dashi) and couldn't be crafted.

### Valkyrien Skies (Rifted Valkyrium)

- Fixes dedicated servers crashing at startup with version 2.3.1.
- Fixes the Ship Helm, Speed Telegraph and Lift Lever, which didn't work and couldn't be broken on dedicated servers.
- Fixes ships staying frozen in a dimension until the server restarts.
- Fixes an error when switching the mode of the VS Wrench on dedicated servers.
- Fixes players being disconnected when they use the controls or a wire on a dedicated server. The server and all players need this mod for that.
- Skips physics and the search for ships in dimensions without ships, making the server faster.
- Keeps every entity from looking for ships around it while none is loaded, making the server faster.
- Remembers whether a world can have ships instead of comparing names for every block that is looked up, making both sides faster.
- Checks whether water inside ships has to be hidden only while an entity updates instead of for every block that is looked up, raising the FPS.

### VintageFix

- Speeds up listing the assets of Minecraft and the mods, making every launch faster.
- Fixes textures staying in memory after they were sent to the graphics card.
- Fixes missing textures on Prompt's cogwheels and cardboard sword.

### Wandering Traders Backport

- Fixes server lag caused by traders endlessly searching for a path to a place they can't reach.
- Makes traders as rare as in Minecraft 1.14 and later. They came about six times as often.

## Dependencies

### Required

- [MixinBooter](https://github.com/CleanroomMC/MixinBooter) 11.18 or later

## License

[LGPL-3.0](LICENSE)
