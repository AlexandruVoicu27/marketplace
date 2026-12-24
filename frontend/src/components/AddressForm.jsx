import { COUNTIES } from '../address.js'

// reads the boxes: { fullName: 'Ana Marin', phone: '07...', street: '...', ... }
export function readAddress(form) {
  const address = Object.fromEntries(new FormData(form))
  for (const name in address) address[name] = address[name].trim()
  address.phone = address.phone.replaceAll(' ', '')
  return address
}

// 12, 12A, 12 bis, 5-7, 12/3: always starts with digits
const STREET_NUMBER = '[0-9]{1,4}([\\-\\/ ]?([A-Za-z]|bis|[0-9]{1,4}))?\\s*'

// a letter typed first doesn't even appear in the box
function startWithDigit(event) {
  const box = event.currentTarget
  if (/^[^0-9]/.test(box.value)) box.value = box.value.replace(/^[^0-9]+/, '')
}

// only digits and spaces, with a + allowed at the start: 0722 123 456, +40722123456
function onlyPhone(event) {
  const box = event.currentTarget
  const clean = box.value.replace(/[^0-9+ ]/g, '').replace(/(?!^)\+/g, '')
  if (clean !== box.value) box.value = clean
}

// ref: the order details page reads the boxes too, when you press "Place order"
export default function AddressForm({ ref, address, onSave }) {
  return (
    <form
      ref={ref}
      className="form address-form"
      onSubmit={(event) => {
        event.preventDefault()
        onSave(readAddress(event.currentTarget))
      }}
    >
      <label className="half">Full name<input name="fullName" defaultValue={address.fullName} maxLength={60} autoComplete="name" required /></label>
      <label className="half">
        Phone
        <input type="tel" name="phone" defaultValue={address.phone} onInput={onlyPhone} maxLength={16} pattern="\s*(\+4)?0(\s*[0-9]){9}\s*" title="10 digits, starting with 0" autoComplete="tel" required />
      </label>
      <label className="half">
        County
        <select name="county" defaultValue={address.county ?? ''} autoComplete="address-level1" required>
          <option value="">Choose a county</option>
          {COUNTIES.map((county) => <option key={county}>{county}</option>)}
        </select>
      </label>
      <label className="half">City or village<input name="city" defaultValue={address.city} maxLength={40} autoComplete="address-level2" required /></label>
      <label className="wide">Street<input name="street" defaultValue={address.street} maxLength={60} autoComplete="address-line1" required /></label>
      <label className="small">
        Number
        <input name="number" defaultValue={address.number} onInput={startWithDigit} maxLength={10} pattern={STREET_NUMBER} title="A number, for example 12, 12A or 5-7" required />
      </label>
      <label className="third">Building (optional)<input name="building" defaultValue={address.building} maxLength={10} /></label>
      <label className="third">Staircase (optional)<input name="staircase" defaultValue={address.staircase} maxLength={5} /></label>
      <label className="third">Apartment (optional)<input name="apartment" defaultValue={address.apartment} maxLength={5} /></label>
      <button className="button button-light">Use this address</button>
    </form>
  )
}
