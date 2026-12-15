import { Pressable, StyleSheet, Text, View } from "react-native";
import { newTab } from "../../state/browse/store";
import { setSearchEngine, useEngines } from "../../state/settings/actions";
import { usePreferences } from "../../state/settings/hooks";
import { font, rolesFor, Symbol } from "../ui";
import { MenuTrigger } from "../ui/MenuTrigger";
import { TRAY_PLACEHOLDER } from "./TrayInput";

export function StartSearchBar({ dark }: { dark: boolean }) {
  const roles = rolesFor(dark);
  const engines = useEngines((s) => s.engines);
  const selectedId = usePreferences((p) => p.searchEngineId);
  const selected = engines.find((engine) => engine.id === selectedId);
  return (
    <View testID="startSearchBar" style={[styles.bar, { backgroundColor: roles.fieldFill, borderColor: roles.fieldStroke }]}>
      <MenuTrigger
        frost={null}
        drawn
        trigger="tap"
        fixedOrder
        dark={dark}
        items={engines.map((engine) => ({
          label: engine.name,
          checked: engine.id === selectedId,
          onPress: () => setSearchEngine(engine.id),
        }))}
      >
        {({ onPress }) => (
          <Pressable
            testID="startSearchEngine"
            accessibilityRole="button"
            accessibilityLabel={`Search engine, ${selected?.name ?? "Google"}`}
            onPress={onPress}
            style={styles.engine}
          >
            <Text numberOfLines={1} style={[font.callout, styles.text, styles.engineName, { color: roles.foregroundPrimary }]}>
              {selected?.name ?? "Google"}
            </Text>
            <Symbol name="chevronDown" size={11} color={roles.foregroundSecondary} />
          </Pressable>
        )}
      </MenuTrigger>
      <View style={[styles.divider, { backgroundColor: roles.divider }]} />
      <Pressable
        testID="startSearchField"
        accessibilityRole="button"
        accessibilityLabel="Search or Enter Address"
        onPress={newTab}
        style={styles.field}
      >
        <Symbol name="magnifyingglass" size={17} color={roles.foregroundSecondary} />
        <Text numberOfLines={1} style={[font.body, styles.text, { color: roles.secondaryLabel }]}>
          {TRAY_PLACEHOLDER}
        </Text>
      </Pressable>
    </View>
  );
}

const styles = StyleSheet.create({
  bar: {
    flexDirection: "row",
    alignItems: "center",
    alignSelf: "stretch",
    height: 52,
    borderRadius: 26,
    borderWidth: StyleSheet.hairlineWidth,
    paddingLeft: 8,
    paddingRight: 20,
  },
  engine: { flexDirection: "row", alignItems: "center", gap: 5, height: 40, paddingHorizontal: 14, borderRadius: 20 },
  engineName: { fontWeight: "600" },
  divider: { width: StyleSheet.hairlineWidth, height: 24, marginHorizontal: 4 },
  field: { flex: 1, flexDirection: "row", alignItems: "center", gap: 10, height: 52, paddingLeft: 10 },
  text: { includeFontPadding: false, textAlignVertical: "center" },
});
