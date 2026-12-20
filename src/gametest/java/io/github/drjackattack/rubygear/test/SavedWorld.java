package io.github.drjackattack.rubygear.test;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.storage.RegionFile;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;

/**
 * Reads a world from its files, as a map viewer does. Blocks are read by the names in the files, so a world made
 * without Ruby Gear and one saved with it are read the same way. The game opens the files for writing, so give this a
 * copy, never the original.
 */
final class SavedWorld {
	private static final Pattern REGION = Pattern.compile("r\\.(-?\\d+)\\.(-?\\d+)\\.mca");
	private static final int BLOCKS_IN_SECTION = 16 * 16 * 16;

	private final Path dir;

	SavedWorld(Path dir) {
		this.dir = dir;
	}

	/** One fully generated chunk: for each 16-high section, by its height number, the name of every block in it. */
	record Chunk(ChunkPos pos, Map<Integer, String[]> sections) {
		int count(Predicate<String> block) {
			int count = 0;

			for (String[] blocks : sections.values()) {
				for (String name : blocks) {
					if (block.test(name)) {
						count++;
					}
				}
			}

			return count;
		}

		/** Says which blocks differ from the same chunk in another save. */
		List<String> differences(Chunk other) {
			List<String> found = new ArrayList<>();

			if (!sections.keySet().equals(other.sections.keySet())) {
				found.add(pos + " has sections " + sections.keySet() + " and " + other.sections.keySet());
				return found;
			}

			for (Map.Entry<Integer, String[]> section : sections.entrySet()) {
				String[] theirs = other.sections.get(section.getKey());

				for (int index = 0; index < BLOCKS_IN_SECTION; index++) {
					if (!section.getValue()[index].equals(theirs[index])) {
						found.add(String.format("%d %d %d: %s became %s", pos.getMinBlockX() + (index & 15),
								section.getKey() * 16 + (index >> 8), pos.getMinBlockZ() + (index >> 4 & 15),
								section.getValue()[index], theirs[index]));
					}
				}
			}

			return found;
		}
	}

	static boolean isRubyOre(String block) {
		return block.contains("rubygear:ruby_ore") || block.contains("rubygear:deepslate_ruby_ore");
	}

	/** Every fully generated Overworld chunk, by its packed position. */
	Map<Long, Chunk> fullOverworldChunks() {
		Map<Long, Chunk> chunks = new TreeMap<>();

		for (Path file : files(dir.resolve("dimensions/minecraft/overworld/region"))) {
			forEachChunkTag(file, (pos, tag) -> {
				if (tag.getStringOr("status", "").equals("minecraft:full")) {
					chunks.put(pos.pack(), new Chunk(pos, sections(tag)));
				}
			});
		}

		return chunks;
	}

	/** Every file of the world that mentions Ruby Gear, in any part of it. */
	List<Path> filesThatMentionRubyGear() {
		List<Path> found = new ArrayList<>();

		for (Path file : files(dir)) {
			if (REGION.matcher(file.getFileName().toString()).matches()) {
				boolean[] mentioned = new boolean[1];
				forEachChunkTag(file, (pos, tag) -> mentioned[0] |= tag.toString().contains("rubygear"));

				if (mentioned[0]) {
					found.add(file);
				}
			} else if (!file.endsWith("session.lock") && contentOf(file).contains("rubygear")) {
				found.add(file);
			}
		}

		return found;
	}

	private static String contentOf(Path file) {
		try {
			return file.toString().endsWith(".json") ? Files.readString(file)
					: NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap()).toString();
		} catch (IOException e) {
			throw new UncheckedIOException(file.toString(), e);
		}
	}

	private static List<Path> files(Path folder) {
		try (Stream<Path> walk = Files.walk(folder)) {
			return walk.filter(Files::isRegularFile).sorted().toList();
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private static void forEachChunkTag(Path file, BiConsumer<ChunkPos, CompoundTag> reader) {
		Matcher name = REGION.matcher(file.getFileName().toString());
		StartupChecks.check(name.matches(), "Not a region file: " + file);
		ChunkPos first = ChunkPos.minFromRegion(Integer.parseInt(name.group(1)), Integer.parseInt(name.group(2)));
		RegionStorageInfo info = new RegionStorageInfo("test", Level.OVERWORLD, "chunk");

		try (RegionFile region = new RegionFile(info, file, file.getParent(), false)) {
			for (int index = 0; index < ChunkPos.REGION_SIZE * ChunkPos.REGION_SIZE; index++) {
				ChunkPos pos = new ChunkPos(first.x() + index % ChunkPos.REGION_SIZE,
						first.z() + index / ChunkPos.REGION_SIZE);

				try (DataInputStream input = region.getChunkDataInputStream(pos)) {
					if (input != null) {
						reader.accept(pos, NbtIo.read(input));
					}
				}
			}
		} catch (IOException e) {
			throw new UncheckedIOException(file.toString(), e);
		}
	}

	private static Map<Integer, String[]> sections(CompoundTag chunk) {
		Map<Integer, String[]> sections = new TreeMap<>();
		ListTag list = chunk.getListOrEmpty("sections");

		for (int i = 0; i < list.size(); i++) {
			CompoundTag section = list.getCompoundOrEmpty(i);

			if (section.contains("block_states")) {
				int height = section.getByteOr("Y", (byte) 0);
				sections.put(height, blocks(section.getCompoundOrEmpty("block_states")));
			}
		}

		StartupChecks.check(!sections.isEmpty(), "A full chunk has no blocks");
		return sections;
	}

	/** Unpacks a section: a list of the kinds of block in it, and for each block its number in that list. */
	private static String[] blocks(CompoundTag states) {
		ListTag palette = states.getListOrEmpty("palette");
		StartupChecks.check(!palette.isEmpty(), "A chunk section lists no blocks: " + states);
		String[] names = new String[palette.size()];

		for (int i = 0; i < names.length; i++) {
			names[i] = palette.get(i).toString();
		}

		String[] blocks = new String[BLOCKS_IN_SECTION];
		long[] data = states.getLongArray("data").orElse(new long[0]);
		int bits = names.length == 1 ? 0 : Math.max(4, 32 - Integer.numberOfLeadingZeros(names.length - 1));
		int perLong = bits == 0 ? 0 : 64 / bits;
		StartupChecks.check(bits == 0 || data.length == (BLOCKS_IN_SECTION + perLong - 1) / perLong,
				"A chunk section is not packed as expected");

		for (int index = 0; index < BLOCKS_IN_SECTION; index++) {
			int number = bits == 0 ? 0
					: (int) (data[index / perLong] >>> (index % perLong * bits) & ((1L << bits) - 1));
			blocks[index] = names[number];
		}

		return blocks;
	}
}
