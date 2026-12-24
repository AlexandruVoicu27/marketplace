const SHAPES = {
  search: <><circle cx="11" cy="11" r="7" /><path d="m20 20-4-4" /></>,
  cart: <><path d="M3 4h2l2.4 11h10.4L20 7H6" /><circle cx="9" cy="20" r="1.4" /><circle cx="17" cy="20" r="1.4" /></>,
  user: <><circle cx="12" cy="8" r="4" /><path d="M4 21c1-5 4-7 8-7s7 2 8 7" /></>,
  box: <><path d="m4 8 8-4 8 4v9l-8 4-8-4z" /><path d="m4 8 8 4 8-4M12 12v9" /></>,
  shop: <><path d="M4 10v10h16V10" /><path d="M3 9l2-5h14l2 5c0 3-4 3-4.5 0-.5 3-4.5 3-4.5 0 0 3-4 3-4.5 0C7 12 3 12 3 9z" /></>,
  chart: <path d="M4 20h16M7 16v-5M12 16V5M17 16V9" />,
  left: <path d="m15 5-7 7 7 7" />,
  right: <path d="m9 5 7 7-7 7" />,
  check: <path d="m5 13 4 4L19 7" />,
  plus: <path d="M12 5v14M5 12h14" />,
  minus: <path d="M5 12h14" />,
}

export default function Icon({ name, size = 20 }) {
  return (
    <svg className="icon" viewBox="0 0 24 24" width={size} height={size} aria-hidden="true">
      {SHAPES[name]}
    </svg>
  )
}
