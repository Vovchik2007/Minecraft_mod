package com.soulcontinent.soul;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Все данные мастера души, хранятся на игроке (capability) и синхронизируются клиенту.
 */
public class SoulData {
    public static final int MAX_LEVEL = 100;
    public static final int MAX_RINGS = 9;

    public boolean awakened;
    public MartialSoul soul = MartialSoul.NONE;
    public int innate;
    public int level;
    public double xp;
    public final List<Integer> rings = new ArrayList<>();
    /** Вид зверя, из которого получено каждое кольцо (определяет аспект навыка). */
    public final List<String> ringSpecies = new ArrayList<>();
    /** Пилюля прорыва: временно повышает предел возраста колец. */
    public int breakthroughTicks;
    /** Ритуал перерождения души (тики до завершения). */
    public int rebirthTicks;
    /** Кость души: возраст зверя и вид, от которого она (вид определяет облик внешней кости). */
    public record Bone(int age, String species) {}

    public final Map<SoulBoneType, Bone> bones = new EnumMap<>(SoulBoneType.class);
    public int[] boneCooldowns = new int[SoulBoneType.values().length];
    public int selectedBone;
    /** Запланированный удар громового топота (правая нога). */
    public boolean slamPending;
    public boolean doubleJumpUsed;
    public int castTicks;
    public float mana;
    public boolean released;
    public boolean meditating;
    public int selected;
    public int[] cooldowns = new int[MAX_RINGS];
    public int trueBodyTicks;
    public int domainTicks;
    public int reflectTicks;
    public int empowerTicks;
    /** Закалка тела (травы, мясо зверей) — повышает предел возраста колец. */
    public int bodyTempering;
    public int kills;
    /** Один раз после первого пробуждения можно отказаться от души и пробудить другую. */
    public boolean canReroll;
    /** Божественное наследие, полученное в гробнице бога (id бога) — пусто, если нет. */
    public String godLegacy = "";

    // Процесс поглощения кольца (только сервер, но прогресс синхронизируется)
    public int absorbEntity = -1;
    public int absorbTicks;
    public int absorbDuration;
    public int absorbAge;

    // Церемония пробуждения
    public int awakeningTicks;

    public boolean isAbsorbing() {
        return absorbEntity >= 0;
    }

    public int maxMana() {
        if (!awakened) return 0;
        double m = 20 + level * 4.0 + innate * 3.0;
        for (int age : rings) m += 6 * RingAge.power(age);
        Bone head = bones.get(SoulBoneType.HEAD);
        if (head != null) m *= 1.0 + 0.1 * RingAge.power(head.age());
        return (int) m;
    }

    public double xpToNext() {
        return 30 + 6 * Math.pow(Math.max(1, level), 1.5);
    }

    /** Нужен ли следующий кольцо, чтобы расти дальше (узкое место на 10, 20, 30…). */
    public boolean atBottleneck() {
        return level > 0 && level < 91 && level % 10 == 0 && rings.size() < level / 10;
    }

    public boolean canAbsorbRing() {
        return awakened && rings.size() < MAX_RINGS && level >= (rings.size() + 1) * 10;
    }

    /** Предел возраста кольца для следующего слота с учётом врождённой силы, костей и закалки. */
    public int nextRingLimit() {
        int slot = Math.min(rings.size(), MAX_RINGS - 1);
        double lim = RingAge.BASE_LIMITS[slot];
        lim *= 1.0 + Math.max(0, innate - 5) * 0.06;
        lim *= 1.0 + bones.size() * 0.12;
        lim *= 1.0 + Math.min(bodyTempering, 200) * 0.004;
        if (breakthroughTicks > 0) lim *= 1.6;
        return (int) lim;
    }

    public int ringAge(int index) {
        return index >= 0 && index < rings.size() ? rings.get(index) : 0;
    }

    /** Божественное кольцо (наследие бога). */
    public boolean ringDivine(int index) {
        String s = ringSpeciesAt(index);
        return s != null && s.startsWith("god:");
    }

    public com.soulcontinent.entity.Mutation ringMutation(int index) {
        return com.soulcontinent.entity.Mutation.ofSpecies(ringSpeciesAt(index));
    }

    public String ringSpeciesAt(int index) {
        return index >= 0 && index < ringSpecies.size() ? ringSpecies.get(index) : "moon_wolf";
    }

    public Aspect ringAspect(int index) {
        return Aspect.of(ringSpeciesAt(index));
    }

    public void addRing(int age, String species) {
        while (ringSpecies.size() < rings.size()) ringSpecies.add("moon_wolf");
        rings.add(age);
        ringSpecies.add(species);
    }

    public void removeRing(int index) {
        while (ringSpecies.size() < rings.size()) ringSpecies.add("moon_wolf");
        if (index < 0 || index >= rings.size()) return;
        rings.remove(index);
        ringSpecies.remove(index);
        selected = Math.min(selected, Math.max(0, rings.size() - 1));
    }

    /** Форма души: меняется каждые 10 уровней (0..10). */
    public int formStage() {
        return Math.max(0, Math.min(10, level / 10));
    }

    public RankInfo rank() {
        return RankInfo.of(level);
    }

    public void reset() {
        awakened = false;
        soul = MartialSoul.NONE;
        innate = 0;
        level = 0;
        xp = 0;
        rings.clear();
        ringSpecies.clear();
        breakthroughTicks = 0;
        rebirthTicks = 0;
        bones.clear();
        boneCooldowns = new int[SoulBoneType.values().length];
        selectedBone = 0;
        mana = 0;
        released = false;
        meditating = false;
        selected = 0;
        cooldowns = new int[MAX_RINGS];
        trueBodyTicks = domainTicks = reflectTicks = empowerTicks = 0;
        bodyTempering = 0;
        kills = 0;
        canReroll = false;
        godLegacy = "";
        absorbEntity = -1;
        absorbTicks = absorbDuration = absorbAge = 0;
        awakeningTicks = 0;
    }

    public CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putBoolean("awakened", awakened);
        t.putString("soul", soul.id);
        t.putInt("innate", innate);
        t.putInt("level", level);
        t.putDouble("xp", xp);
        t.putIntArray("rings", rings.stream().mapToInt(Integer::intValue).toArray());
        net.minecraft.nbt.ListTag rs = new net.minecraft.nbt.ListTag();
        for (String s : ringSpecies) rs.add(net.minecraft.nbt.StringTag.valueOf(s));
        t.put("ringSpecies", rs);
        t.putInt("breakthrough", breakthroughTicks);
        t.putInt("rebirth", rebirthTicks);
        CompoundTag b = new CompoundTag();
        bones.forEach((k, v) -> {
            CompoundTag bt = new CompoundTag();
            bt.putInt("age", v.age());
            bt.putString("species", v.species());
            b.put(k.id, bt);
        });
        t.put("bones", b);
        t.putIntArray("boneCd", boneCooldowns);
        t.putInt("selBone", selectedBone);
        t.putFloat("mana", mana);
        t.putBoolean("released", released);
        t.putBoolean("meditating", meditating);
        t.putInt("selected", selected);
        t.putIntArray("cooldowns", cooldowns);
        t.putInt("trueBody", trueBodyTicks);
        t.putInt("domain", domainTicks);
        t.putInt("reflect", reflectTicks);
        t.putInt("empower", empowerTicks);
        t.putInt("tempering", bodyTempering);
        t.putInt("kills", kills);
        t.putBoolean("canReroll", canReroll);
        t.putString("godLegacy", godLegacy);
        t.putInt("absorbEntity", absorbEntity);
        t.putInt("absorbTicks", absorbTicks);
        t.putInt("absorbDuration", absorbDuration);
        t.putInt("absorbAge", absorbAge);
        t.putInt("awakeningTicks", awakeningTicks);
        return t;
    }

    public void load(CompoundTag t) {
        awakened = t.getBoolean("awakened");
        soul = MartialSoul.byId(t.getString("soul"));
        innate = t.getInt("innate");
        level = t.getInt("level");
        xp = t.getDouble("xp");
        rings.clear();
        for (int a : t.getIntArray("rings")) rings.add(a);
        ringSpecies.clear();
        net.minecraft.nbt.ListTag rs = t.getList("ringSpecies", Tag.TAG_STRING);
        for (int i = 0; i < rs.size(); i++) ringSpecies.add(rs.getString(i));
        while (ringSpecies.size() < rings.size()) ringSpecies.add("moon_wolf");
        breakthroughTicks = t.getInt("breakthrough");
        rebirthTicks = t.getInt("rebirth");
        bones.clear();
        CompoundTag b = t.getCompound("bones");
        for (String k : b.getAllKeys()) {
            SoulBoneType bt = SoulBoneType.byId(k);
            if (bt == null) continue;
            if (b.contains(k, Tag.TAG_COMPOUND)) bones.put(bt, new Bone(b.getCompound(k).getInt("age"), b.getCompound(k).getString("species")));
            else bones.put(bt, new Bone(b.getInt(k), "moon_wolf"));
        }
        int[] bc = t.getIntArray("boneCd");
        boneCooldowns = new int[SoulBoneType.values().length];
        System.arraycopy(bc, 0, boneCooldowns, 0, Math.min(bc.length, boneCooldowns.length));
        selectedBone = t.getInt("selBone");
        {
        }
        mana = t.getFloat("mana");
        released = t.getBoolean("released");
        meditating = t.getBoolean("meditating");
        selected = t.getInt("selected");
        if (t.contains("cooldowns", Tag.TAG_INT_ARRAY)) {
            int[] c = t.getIntArray("cooldowns");
            cooldowns = new int[MAX_RINGS];
            System.arraycopy(c, 0, cooldowns, 0, Math.min(c.length, MAX_RINGS));
        }
        trueBodyTicks = t.getInt("trueBody");
        domainTicks = t.getInt("domain");
        reflectTicks = t.getInt("reflect");
        empowerTicks = t.getInt("empower");
        bodyTempering = t.getInt("tempering");
        kills = t.getInt("kills");
        canReroll = t.getBoolean("canReroll");
        godLegacy = t.getString("godLegacy");
        absorbEntity = t.contains("absorbEntity") ? t.getInt("absorbEntity") : -1;
        absorbTicks = t.getInt("absorbTicks");
        absorbDuration = t.getInt("absorbDuration");
        absorbAge = t.getInt("absorbAge");
        awakeningTicks = t.getInt("awakeningTicks");
    }

    public void copyFrom(SoulData o) {
        load(o.save());
    }
}
