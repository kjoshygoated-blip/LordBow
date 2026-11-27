package com.kartik.kodanda;

import net.minecraft.network.chat.Component;

import java.util.Locale;

/** 108 astras. Each one is a color plus one or two effect "recipes" (Fx) with a size/strength number. */
public enum ArrowKind {
    BRAHMASTRA("Brahmastra", 0xFFD700, Fx.BLAST, 5),
    BRAHMASHIRA("Brahmashira", 0xFFB000, Fx.BLAST, 20),
    NARAYANASTRA("Narayanastra", 0x3A8DFF, Fx.RAIN, 40),
    INDRASTRA("Indrastra", 0xFFFF40, Fx.LIGHTNING, 8),
    VARUNASTRA("Varunastra", 0x33CCFF, Fx.HEAL, 7),
    AGNEYASTRA("Agneyastra", 0xFF3311, Fx.FIRE, 6),
    VAYAVYASTRA("Vayavyastra", 0x55FF77, Fx.TORNADO, 120),
    FLYING_OP("Flying OP", 0xFFE066, Fx.FLYING, 0),
    DANDACHAKRA("Dandachakra", 0x8B5A2B, Fx.CHAKRA, 6),
    DHARMACHAKRA("Dharmachakra", 0xFFE082, Fx.CHAKRA, 7, Fx.SHIELD, 8),
    KALACHAKRA("Kalachakra", 0x4B0082, Fx.CHAKRA, 8, Fx.DARK, 6),
    VISHNUCHAKRA("Vishnuchakra", 0x00BFFF, Fx.CHAKRA, 9),
    INDRACHAKRA("Indrachakra", 0xFFFF99, Fx.CHAKRA, 7, Fx.LIGHTNING, 3),
    VAJRASTRA("Vajrastra", 0xE0F7FF, Fx.SHOCK, 10, Fx.LIGHTNING, 4),
    SHIVASHULA("Shivashula", 0x6A5ACD, Fx.LANCE, 30, Fx.LIGHTNING, 2),
    AISHIKASTRA("Aishikastra", 0xDEB887, Fx.LANCE, 20, Fx.KNOCKUP, 6),
    MODAKIGADA("Modakigada", 0xB8860B, Fx.SHOCK, 7),
    SHIKHARIGADA("Shikharigada", 0xA0522D, Fx.SHOCK, 9, Fx.KNOCKUP, 7),
    DHARMAPASHA("Dharmapasha", 0xFFD54F, Fx.STUN, 6),
    KALAPASHA("Kalapasha", 0x2F2F4F, Fx.STUN, 8, Fx.DARK, 6),
    VARUNAPASHA("Varunapasha", 0x1E90FF, Fx.STUN, 7, Fx.FREEZE, 5),
    SHUSHKASHANI("Shushkashani", 0xCDAA7D, Fx.LIGHTNING, 4, Fx.FIRE, 4),
    ARDRASHANI("Ardrashani", 0x5DADE2, Fx.LIGHTNING, 4, Fx.RAIN, 8),
    PINAKASTRA("Pinakastra", 0x7B68EE, Fx.BLAST, 9, Fx.SHOCK, 8),
    HAYASHIRASTRA("Hayashirastra", 0xFFA07A, Fx.FIRE, 8, Fx.PULL, 8),
    KRAUNCHASTRA("Kraunchastra", 0x9ACD32, Fx.CONFUSE, 9, Fx.KNOCKUP, 6),
    SHAKTIDVAYA("Shaktidvaya", 0xFF6347, Fx.LANCE, 25, Fx.BLAST, 4),
    KANKALASTRA("Kankalastra", 0xDCDCDC, Fx.LANCE, 22, Fx.POISON, 5),
    MUSALASTRA("Musalastra", 0x8B4513, Fx.SHOCK, 8, Fx.BLAST, 4),
    KAPALASTRA("Kapalastra", 0xE6E6FA, Fx.DARK, 7, Fx.POISON, 6),
    KANKANASTRA("Kankanastra", 0xFFC0CB, Fx.CONFUSE, 8, Fx.DRAIN, 7),
    VIDYADHARASTRA("Vidyadharastra", 0x87CEFA, Fx.LEVITATE, 8, Fx.BUFF, 8),
    NANDANASTRA("Nandanastra", 0xF0E68C, Fx.CHAKRA, 5, Fx.DRAIN, 6),
    GANDHARVASTRA("Gandharvastra", 0xFF69B4, Fx.BUFF, 10, Fx.SHIELD, 8),
    MANAVASTRA("Manavastra", 0xFFDAB9, Fx.STUN, 8, Fx.CONFUSE, 8),
    PRASVAPANASTRA("Prasvapanastra", 0x483D8B, Fx.STUN, 12, Fx.DARK, 8),
    PRASHAMANASTRA("Prashamanastra", 0x98FB98, Fx.SHIELD, 10, Fx.HEAL, 8),
    SAURASTRA("Saurastra", 0xFFA500, Fx.SUN, 10, Fx.FIRE, 5),
    DARPANASTRA("Darpanastra", 0xC0C0FF, Fx.CONFUSE, 10, Fx.PULL, 6),
    SHOSHANASTRA("Shoshanastra", 0xCD853F, Fx.DRAIN, 9),
    SANTAPANASTRA("Santapanastra", 0xFF4500, Fx.FIRE, 6, Fx.POISON, 7),
    VILAPANASTRA("Vilapanastra", 0x708090, Fx.CONFUSE, 9, Fx.DARK, 5),
    MADANASTRA("Madanastra", 0xFF1493, Fx.CONFUSE, 10, Fx.HEAL, 6),
    PAISHACHASTRA("Paishachastra", 0x556B2F, Fx.CONFUSE, 10, Fx.DARK, 8),
    TAMASASTRA("Tamasastra", 0x191970, Fx.DARK, 12),
    SAUMANASTRA("Saumanastra", 0xF5F5DC, Fx.HEAL, 10, Fx.BUFF, 8),
    SAMVARTASTRA("Samvartastra", 0xDC143C, Fx.METEOR, 12),
    MAUSALASTRA("Mausalastra", 0xA52A2A, Fx.SHOCK, 9, Fx.METEOR, 6),
    SATYASTRA("Satyastra", 0xFFFACD, Fx.LANCE, 25, Fx.SHIELD, 8),
    MAYADHARASTRA("Mayadharastra", 0x9370DB, Fx.CONFUSE, 12, Fx.LEVITATE, 8),
    TEJAPRABHASTRA("Tejaprabhastra", 0xFFFF00, Fx.SUN, 12, Fx.BLAST, 6),
    SOMASTRA("Somastra", 0xDCDCFF, Fx.MOON, 10, Fx.HEAL, 8),
    SHISHIRASTRA("Shishirastra", 0xB0E0E6, Fx.FREEZE, 10),
    TVASHTRASTRA("Tvashtrastra", 0xB87333, Fx.BLAST, 8, Fx.KNOCKUP, 6),
    SUDAMANASTRA("Sudamanastra", 0x00CED1, Fx.RAIN, 10, Fx.TORNADO, 80),
    SHITESHU("Shiteshu", 0xAFEEEE, Fx.FREEZE, 8, Fx.RAIN, 10),
    AINDRASTRA("Aindrastra", 0xFFEA00, Fx.LIGHTNING, 5, Fx.SHOCK, 8),
    PASHUPATASTRA("Pashupatastra", 0xFF0000, Fx.BLAST, 20, Fx.FIRE, 12),
    VAISHNAVASTRA("Vaishnavastra", 0x1E90FF, Fx.BLAST, 12, Fx.RAIN, 20),
    NAGAPASHA("Nagapasha", 0x2E8B57, Fx.STUN, 10, Fx.POISON, 8),
    NAGASTRA("Nagastra", 0x006400, Fx.POISON, 10, Fx.RAIN, 10),
    SARPASTRA("Sarpastra", 0x32CD32, Fx.POISON, 9, Fx.KNOCKUP, 5),
    GARUDASTRA("Garudastra", 0xFFA500, Fx.TORNADO, 100, Fx.SHOCK, 10),
    SAMMOHANASTRA("Sammohanastra", 0xDA70D6, Fx.CONFUSE, 14),
    RUDRASTRA("Rudrastra", 0xB22222, Fx.FIRE, 10, Fx.LIGHTNING, 5),
    BRAHMANDASTRA("Brahmandastra", 0xFFD700, Fx.BLAST, 18, Fx.SHOCK, 12),
    SUDARSHANASTRA("Sudarshanastra", 0xFFD700, Fx.CHAKRA, 10, Fx.BLAST, 6),
    KAUMODAKI("Kaumodaki", 0xFFC125, Fx.SHOCK, 12),
    ANJALIKASTRA("Anjalikastra", 0xBA55D3, Fx.LANCE, 24, Fx.LIGHTNING, 2),
    AMOGHASHAKTI("Amoghashakti", 0xDC143C, Fx.LANCE, 40),
    MAYASTRA("Mayastra", 0x6A0DAD, Fx.DARK, 10, Fx.CONFUSE, 10),
    NIKUMBHILASTRA("Nikumbhilastra", 0xB22222, Fx.FIRE, 9, Fx.DARK, 6),
    RAMABANA("Ramabana", 0xFFD700, Fx.BLAST, 10, Fx.LANCE, 20),
    SETUBANDHASTRA("Setubandhastra", 0x1E90FF, Fx.SHIELD, 12, Fx.RAIN, 12),
    SANJEEVANI("Sanjeevani", 0x7CFC00, Fx.HEAL, 12, Fx.BUFF, 10),
    HANUMASTRA("Hanumastra", 0xFF8C00, Fx.SHOCK, 10, Fx.BUFF, 10),
    LAKSHMANAREKHA("Lakshmanarekha", 0xFFD700, Fx.SHIELD, 14, Fx.KNOCKUP, 6),
    JATAYUSTRA("Jatayustra", 0xCD853F, Fx.LANCE, 18, Fx.TORNADO, 60),
    DASHAMUKHASTRA("Dashamukhastra", 0x8B0000, Fx.METEOR, 10, Fx.BLAST, 8),
    MUDGARASTRA("Mudgarastra", 0x808080, Fx.SHOCK, 12, Fx.KNOCKUP, 8),
    INDRAJITASTRA("Indrajitastra", 0x4B0082, Fx.DARK, 10, Fx.LIGHTNING, 4),
    KABANDHASTRA("Kabandhastra", 0x8B4513, Fx.PULL, 10, Fx.DRAIN, 8),
    VIRADHASTRA("Viradhastra", 0x696969, Fx.STUN, 9),
    SWARNAMRIGA("Swarnamriga", 0xFFD700, Fx.LEVITATE, 9, Fx.CONFUSE, 9),
    RAKSHASASAMHARA("Rakshasasamhara", 0xFF4500, Fx.RAIN, 20, Fx.METEOR, 8),
    VALIVADHASTRA("Valivadhastra", 0x8B0000, Fx.LANCE, 30, Fx.KNOCKUP, 5),
    SAPTATALASTRA("Saptatalastra", 0x9ACD32, Fx.LANCE, 18, Fx.RAIN, 8),
    SAMUDRASHOSHANA("Samudrashoshana", 0x00CED1, Fx.DRAIN, 12, Fx.FIRE, 6),
    JALASTRA("Jalastra", 0x4169E1, Fx.HEAL, 10, Fx.RAIN, 10),
    PARJANYASTRA("Parjanyastra", 0x4682B4, Fx.RAIN, 20, Fx.LIGHTNING, 3),
    PARVATASTRA("Parvatastra", 0x8B7355, Fx.METEOR, 14, Fx.KNOCKUP, 8),
    SHESHASTRA("Sheshastra", 0xFFFFFF, Fx.PULL, 12, Fx.STUN, 8),
    KALAGNI("Kalagni", 0xFF4500, Fx.FIRE, 10, Fx.BLAST, 8),
    YAMASTRA("Yamastra", 0x2F4F4F, Fx.DRAIN, 10, Fx.DARK, 8),
    KUBERASTRA("Kuberastra", 0xFFD700, Fx.HEAL, 10, Fx.SHIELD, 10),
    DHUMRASTRA("Dhumrastra", 0x808080, Fx.DARK, 9, Fx.FIRE, 6),
    MARUTASTRA("Marutastra", 0x98FB98, Fx.TORNADO, 100, Fx.KNOCKUP, 8),
    CHANDRAHASA("Chandrahasa", 0xC0C0C0, Fx.LANCE, 28, Fx.CHAKRA, 5),
    TRIPURANTAKA("Tripurantaka", 0xFF6A00, Fx.FIRE, 14, Fx.BLAST, 10),
    VASUKIASTRA("Vasukiastra", 0x006400, Fx.STUN, 10, Fx.POISON, 10),
    TAKSHAKASTRA("Takshakastra", 0x228B22, Fx.POISON, 12, Fx.LIGHTNING, 3),
    ASHVAMEDHASTRA("Ashvamedhastra", 0xFFD700, Fx.BUFF, 14, Fx.SHIELD, 10),
    PUTRAKAMESHTI("Putrakameshti", 0xFFE4B5, Fx.HEAL, 14, Fx.BUFF, 8),
    SHILASTRA("Shilastra", 0x808080, Fx.STUN, 12, Fx.FREEZE, 6),
    BHUMASTRA("Bhumastra", 0x8B4513, Fx.SHOCK, 11, Fx.KNOCKUP, 9),
    LANKADAHANA("Lankadahana", 0xFF4500, Fx.FIRE, 14, Fx.TORNADO, 80),
    RAVANAVADHA("Ravanavadha", 0xFFFFFF, Fx.BLAST, 20, Fx.LIGHTNING, 6),
    MAHAKODANDA("Mahakodanda", 0xFFD700, Fx.BLAST, 20, Fx.CHAKRA, 10);

    /** The building-block effects. The number next to each one in the list above is its size. */
    public enum Fx {
        BLAST(0),      // explosion, number = radius
        FIRE(25),      // fire explosion, number = radius
        LIGHTNING(25), // number = bolts
        RAIN(40),      // arrows from the sky, number = arrows per tick (for 25 ticks)
        TORNADO(30),   // wind that pushes hostile mobs away, number = duration in ticks
        HEAL(20),      // heals friends, number = radius
        FREEZE(25),    // freezes and slows foes, number = radius
        STUN(30),      // locks foes in place and makes them harmless, number = radius
        CONFUSE(25),   // nausea + blindness + weakness, number = radius
        POISON(25),    // poison + wither, number = radius
        PULL(30),      // gravity well that drags foes in, number = radius
        SHOCK(30),     // shockwave that blasts foes away, number = radius
        SHIELD(30),    // resistance + absorption for friends, number = radius
        BUFF(40),      // speed + strength + regen for friends, number = radius
        SUN(40),       // sets day, blinds and burns foes, number = radius
        MOON(40),      // sets night, heals friends, number = radius
        METEOR(50),    // falling fire explosions, number = meteors
        CHAKRA(40),    // spinning disc that cuts foes for 4 seconds, number = radius
        DRAIN(25),     // damages foes and heals you, number = radius
        LEVITATE(25),  // lifts foes into the air, number = radius
        DARK(30),      // darkness + blindness, number = radius
        LANCE(20),     // huge single hit, number = damage
        KNOCKUP(20),   // launches foes upward, number = radius
        FLYING(0);     // Flying OP (special)

        public final int cd;

        Fx(int cd) {
            this.cd = cd;
        }
    }

    public final String label;
    public final int color;
    public final int cooldown;
    public final Fx fx;
    public final int p;
    public final Fx fx2;
    public final int p2;

    ArrowKind(String label, int color, Fx fx, int p) {
        this(label, color, fx, p, null, 0);
    }

    ArrowKind(String label, int color, Fx fx, int p, Fx fx2, int p2) {
        this.label = label;
        this.color = color;
        this.fx = fx;
        this.p = p;
        this.fx2 = fx2;
        this.p2 = p2;
        int cd = fx.cd + (fx2 != null ? fx2.cd / 2 : 0);
        if (fx == Fx.BLAST) cd = 10 + p * 3;
        this.cooldown = cd;
    }

    public ArrowKind next() {
        return byIndex(ordinal() + 1);
    }

    public static ArrowKind byIndex(int i) {
        ArrowKind[] v = values();
        return v[Math.floorMod(i, v.length)];
    }

    /** Command-friendly name, e.g. "flyingop". */
    public String id() {
        return label.toLowerCase(Locale.ROOT).replace(" ", "");
    }

    public static ArrowKind byId(String id) {
        String s = id.toLowerCase(Locale.ROOT);
        for (ArrowKind k : values()) {
            if (k.id().equals(s)) return k;
        }
        return null;
    }

    /** Support astras don't hurt on a direct hit. */
    public boolean friendly() {
        return fx == Fx.HEAL || fx == Fx.SHIELD || fx == Fx.BUFF || fx == Fx.MOON;
    }

    public Component displayName() {
        return Component.literal(label).withStyle(s -> s.withColor(color).withBold(true));
    }
}
