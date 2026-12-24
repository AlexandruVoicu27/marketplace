export const COUNTIES = [
  'Alba', 'Arad', 'Argeș', 'Bacău', 'Bihor', 'Bistrița-Năsăud', 'Botoșani', 'Brașov', 'Brăila', 'București',
  'Buzău', 'Caraș-Severin', 'Călărași', 'Cluj', 'Constanța', 'Covasna', 'Dâmbovița', 'Dolj', 'Galați', 'Giurgiu',
  'Gorj', 'Harghita', 'Hunedoara', 'Ialomița', 'Iași', 'Ilfov', 'Maramureș', 'Mehedinți', 'Mureș', 'Neamț',
  'Olt', 'Prahova', 'Satu Mare', 'Sălaj', 'Sibiu', 'Suceava', 'Teleorman', 'Timiș', 'Tulcea', 'Vaslui',
  'Vâlcea', 'Vrancea',
]

// { street: 'Strada Lalelelor', number: '12', building: 'B2', ... } -> "Strada Lalelelor nr. 12, bl. B2, ap. 4, Cluj-Napoca, Cluj"
export function formatAddress(address) {
  return [
    `${address.street} nr. ${address.number}`,
    address.building && `bl. ${address.building}`,
    address.staircase && `sc. ${address.staircase}`,
    address.apartment && `ap. ${address.apartment}`,
    address.city,
    address.county,
  ].filter(Boolean).join(', ')   // filter: skip the boxes that were left empty
}
