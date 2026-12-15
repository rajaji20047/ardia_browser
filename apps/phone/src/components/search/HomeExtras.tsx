import { useEffect, useMemo, useState } from "react";
import { Pressable, StyleSheet, Text, View } from "react-native";
import { openPage } from "../../state/browse/store";
import { history } from "../../state/history/store";
import { usePreferences } from "../../state/settings/hooks";
import { savePreference } from "../../state/settings/store";

type Shortcut = { name: string; url: string; color: string };

const DEFAULT_SHORTCUTS: Shortcut[] = [
  { name: "YouTube", url: "https://www.youtube.com", color: "#c4302b" },
  { name: "Google", url: "https://www.google.com", color: "#3b6ea5" },
  { name: "GitHub", url: "https://github.com", color: "#3a3f44" },
  { name: "Wikipedia", url: "https://en.wikipedia.org", color: "#5a5a5a" },
];

const WALLPAPERS: Record<string, string> = {
  forest: "rgba(46, 94, 64, 0.35)",
  ocean: "rgba(38, 84, 124, 0.35)",
  plum: "rgba(96, 54, 110, 0.35)",
  ember: "rgba(130, 66, 38, 0.35)",
  none: "rgba(128, 128, 128, 0.18)",
};
const WALLPAPER_ORDER = Object.keys(WALLPAPERS);

function parseShortcuts(raw: string): Shortcut[] {
  if (!raw) return DEFAULT_SHORTCUTS;
  try {
    const parsed = JSON.parse(raw) as Shortcut[];
    return Array.isArray(parsed) ? parsed.filter((s) => s && typeof s.name === "string" && typeof s.url === "string" && typeof s.color === "string") : DEFAULT_SHORTCUTS;
  } catch {
    return DEFAULT_SHORTCUTS;
  }
}

const hostOf = (url: string) => {
  try {
    return new URL(url).hostname.replace(/^www\./, "");
  } catch {
    return url;
  }
};

export function HomeClock({ dark }: { dark: boolean }) {
  const wallpaper = usePreferences((p) => p.homeWallpaper);
  const [now, setNow] = useState(() => new Date());
  useEffect(() => {
    const timer = setInterval(() => setNow(new Date()), 30_000);
    return () => clearInterval(timer);
  }, []);
  const ink = dark ? "#f2f2f2" : "#1c1c1e";
  const faint = dark ? "rgba(242,242,242,0.65)" : "rgba(28,28,30,0.6)";
  const cycleWallpaper = () => {
    const next = WALLPAPER_ORDER[(WALLPAPER_ORDER.indexOf(wallpaper) + 1) % WALLPAPER_ORDER.length]!;
    savePreference("homeWallpaper", next);
  };
  return (
    <Pressable accessibilityRole="button" accessibilityLabel="Change home colour" onPress={cycleWallpaper} style={styles.clock}>
      <Text style={[styles.time, { color: ink }]}>{now.toLocaleTimeString([], { hour: "numeric", minute: "2-digit" })}</Text>
      <Text style={[styles.date, { color: faint }]}>{now.toLocaleDateString([], { weekday: "long", day: "numeric", month: "long" })}</Text>
    </Pressable>
  );
}

export function HomeExtras({ dark }: { dark: boolean }) {
  const rawShortcuts = usePreferences((p) => p.homeShortcuts);
  const wallpaper = usePreferences((p) => p.homeWallpaper);
  const shortcuts = useMemo(() => parseShortcuts(rawShortcuts), [rawShortcuts]);
  const [tick, setTick] = useState(0);
  useEffect(() => {
    const timer = setInterval(() => setTick((t) => t + 1), 5000);
    return () => clearInterval(timer);
  }, []);
  const recent = useMemo(() => {
    try {
      const shortcutHosts = new Set(shortcuts.map((s) => hostOf(s.url)));
      return history()
        .summary()
        .filter((row) => /^https?:\/\//.test(row.url) && !shortcutHosts.has(hostOf(row.url)))
        .slice(0, 3);
    } catch {
      return [];
    }
  }, [shortcuts, tick]);
  const ink = dark ? "#f2f2f2" : "#1c1c1e";
  const faint = dark ? "rgba(242,242,242,0.65)" : "rgba(28,28,30,0.6)";
  const removeShortcut = (url: string) =>
    savePreference("homeShortcuts", JSON.stringify(shortcuts.filter((s) => s.url !== url)));
  const addRecentAsShortcut = () => {
    const row = recent[0];
    if (!row) return;
    const name = hostOf(row.url).slice(0, 14);
    savePreference("homeShortcuts", JSON.stringify([...shortcuts, { name, url: `https://${hostOf(row.url)}`, color: "#4a6741" }].slice(0, 8)));
  };
  return (
    <View testID="homeExtras" style={[styles.card, { backgroundColor: WALLPAPERS[wallpaper] ?? WALLPAPERS.none }]}>
      <View style={styles.grid}>
        {shortcuts.map((shortcut) => (
          <Pressable
            key={shortcut.url}
            accessibilityRole="button"
            accessibilityLabel={shortcut.name}
            onPress={() => openPage(shortcut.url, "typed")}
            onLongPress={() => removeShortcut(shortcut.url)}
            style={styles.tile}
          >
            <View style={[styles.badge, { backgroundColor: shortcut.color }]}>
              <Text style={styles.badgeText}>{shortcut.name.slice(0, 1).toUpperCase()}</Text>
            </View>
            <Text numberOfLines={1} style={[styles.tileName, { color: ink }]}>
              {shortcut.name}
            </Text>
          </Pressable>
        ))}
        {!shortcuts.length ? (
          <Pressable accessibilityRole="button" accessibilityLabel="Restore default shortcuts" onPress={() => savePreference("homeShortcuts", "")} style={styles.tile}>
            <View style={[styles.badge, styles.addBadge]}>
              <Text style={[styles.badgeText, { color: ink }]}>+</Text>
            </View>
            <Text numberOfLines={1} style={[styles.tileName, { color: ink }]}>Defaults</Text>
          </Pressable>
        ) : null}
        {shortcuts.length < 8 && recent.length ? (
          <Pressable accessibilityRole="button" accessibilityLabel="Add recent site as shortcut" onPress={addRecentAsShortcut} style={styles.tile}>
            <View style={[styles.badge, styles.addBadge]}>
              <Text style={[styles.badgeText, { color: ink }]}>+</Text>
            </View>
            <Text numberOfLines={1} style={[styles.tileName, { color: ink }]}>
              Add
            </Text>
          </Pressable>
        ) : null}
      </View>
      {recent.length ? (
        <View style={styles.recent}>
          {recent.map((row) => (
            <Pressable key={row.url} accessibilityRole="button" onPress={() => openPage(row.url, "typed")} style={styles.recentRow}>
              <Text numberOfLines={1} style={[styles.recentTitle, { color: ink }]}>
                {row.title || hostOf(row.url)}
              </Text>
              <Text numberOfLines={1} style={[styles.recentHost, { color: faint }]}>
                {hostOf(row.url)}
              </Text>
            </Pressable>
          ))}
        </View>
      ) : null}
    </View>
  );
}

const styles = StyleSheet.create({
  card: { alignSelf: "stretch", borderRadius: 28, paddingVertical: 18, paddingHorizontal: 18, marginTop: 24 },
  clock: { alignItems: "center", marginBottom: 20 },
  time: { fontSize: 40, fontWeight: "300" },
  date: { fontSize: 14, marginTop: 2 },
  grid: { flexDirection: "row", flexWrap: "wrap", justifyContent: "center", gap: 14 },
  tile: { width: 64, alignItems: "center", gap: 6 },
  badge: { width: 52, height: 52, borderRadius: 26, alignItems: "center", justifyContent: "center" },
  addBadge: { backgroundColor: "rgba(128,128,128,0.25)" },
  badgeText: { color: "#ffffff", fontSize: 22, fontWeight: "600" },
  tileName: { fontSize: 12 },
  recent: { marginTop: 16, gap: 10 },
  recentRow: { flexDirection: "row", justifyContent: "space-between", gap: 12 },
  recentTitle: { flex: 1, fontSize: 14 },
  recentHost: { fontSize: 13 },
});
