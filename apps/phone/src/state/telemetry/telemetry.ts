import { create } from "zustand";
import type { SharingSource } from "../../lib/telemetryGate";
import type { Counted } from "../../lib/telemetrySchema";
import { setUsageConsent } from "../../platform/telemetry";

// Fork: anonymous usage sharing is removed entirely. Nothing is counted,
// stored, or sent anywhere; every entry point below is a no-op and the
// native side is told consent is off so it stops counting too.
export const useUsageSharing = create<{ sharing: boolean }>()(() => ({ sharing: false }));

let started = false;

export function startTelemetry() {
  if (started) return;
  started = true;
  setUsageConsent(false);
}

export const setUsageSharing = (_on: boolean, _source: SharingSource) => undefined;

export function countPublicUsage(_field: Counted) {}

export function countUsage(_field: Counted) {}

export function countTabUndo(_kind: "close_all" | "move_to_space", _incognito: boolean) {}

export const usageCountingWindow = (): ((field: Counted) => void) => () => undefined;

export const publicUsageCountingWindow = (): ((field: Counted) => void) => () => undefined;

export async function reportLaunch(_firstScreenAt: number) {}

export async function reportLaunchTray(_trayUpAt: number) {}

export async function reportLaunchPage(_uncoveredAt: number, _cover: "drawn" | "cap") {}

export function reportSearchOpen(_openMs: number) {}

export function reportSearchSuggest(_localMs: number, _remoteMs: number) {}

export function usageToday(): { day: string | null; counts: Partial<Record<Counted, number>>; sharing: boolean } {
  return { day: null, counts: {}, sharing: false };
}
