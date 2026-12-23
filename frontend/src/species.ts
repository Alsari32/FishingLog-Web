// The backend uses names like WALLEYE. These are the names people see
export const SPECIES_NAMES = {
  COMMON_CARP: 'Common Carp',
  CHANNEL_CATFISH: 'Channel Catfish',
  BLUE_CATFISH: 'Blue Catfish',
  LARGEMOUTH_BASS: 'Largemouth Bass',
  SMALLMOUTH_BASS: 'Smallmouth Bass',
  RAINBOW_TROUT: 'Rainbow Trout',
  BROWN_TROUT: 'Brown Trout',
  BLUEGILL: 'Bluegill',
  NORTHERN_PIKE: 'Northern Pike',
  WALLEYE: 'Walleye',
  PERCH: 'Perch',
  STURGEON: 'Sturgeon',
  OTHER: 'Other',
} as const

export type Species = keyof typeof SPECIES_NAMES
