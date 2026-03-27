export type CartoonMarkerKind =
  | 'PLACE'
  | 'EVENT'
  | 'ACTIVITY'
  | 'ALERT'
  | 'PERSON'
  | 'LOCATION';

export interface CartoonMarkerOptions {
  live?: boolean;
  size?: number;
  title?: string;
}

interface CartoonMarkerPalette {
  primary: string;
  secondary: string;
  badge: string;
  blush: string;
}

const MARKER_WIDTH = 72;
const MARKER_HEIGHT = 88;
const MARKER_OUTLINE = '#2d201a';
const FACE_FILL = '#fffaf3';

const MARKER_PALETTES: Record<CartoonMarkerKind, CartoonMarkerPalette> = {
  PLACE: {
    primary: '#33b267',
    secondary: '#25814a',
    badge: '#1e6a3c',
    blush: '#ffc4ba'
  },
  EVENT: {
    primary: '#9a63eb',
    secondary: '#6f3fc4',
    badge: '#5b30a6',
    blush: '#ffd0dc'
  },
  ACTIVITY: {
    primary: '#26b6a4',
    secondary: '#0f8679',
    badge: '#0d6f66',
    blush: '#ffd3bf'
  },
  ALERT: {
    primary: '#ff6b5a',
    secondary: '#d94d3b',
    badge: '#b83a2d',
    blush: '#ffd2bf'
  },
  PERSON: {
    primary: '#4a90e2',
    secondary: '#2c6fc3',
    badge: '#1f5aa6',
    blush: '#ffc9cf'
  },
  LOCATION: {
    primary: '#f99c57',
    secondary: '#d97a2b',
    badge: '#b85f16',
    blush: '#ffd0b5'
  }
};

export function getCartoonMarkerColor(kind: CartoonMarkerKind): string {
  return MARKER_PALETTES[kind].primary;
}

export function getCartoonMarkerDataUrl(kind: CartoonMarkerKind, options: CartoonMarkerOptions = {}): string {
  return `data:image/svg+xml;charset=UTF-8,${encodeURIComponent(getCartoonMarkerSvg(kind, options))}`;
}

export function loadCartoonMarkerImage(
  kind: CartoonMarkerKind,
  options: CartoonMarkerOptions = {}
): Promise<HTMLImageElement> {
  return new Promise((resolve, reject) => {
    const image = new Image();
    image.decoding = 'async';
    image.onload = () => resolve(image);
    image.onerror = () => reject(new Error(`Could not load cartoon marker image for ${kind}`));
    image.src = getCartoonMarkerDataUrl(kind, options);
  });
}

export function createCartoonMarkerElement(
  kind: CartoonMarkerKind,
  options: CartoonMarkerOptions = {}
): HTMLDivElement {
  const size = options.size ?? 56;
  const height = Math.round(size * (MARKER_HEIGHT / MARKER_WIDTH));
  const element = document.createElement('div');

  element.className = 'wheres-cartoon-marker';
  element.setAttribute('role', 'img');
  element.setAttribute('aria-label', options.title ?? `${kind.toLowerCase()} marker`);
  element.style.width = `${size}px`;
  element.style.height = `${height}px`;
  element.style.backgroundImage = `url("${getCartoonMarkerDataUrl(kind, { ...options, size })}")`;
  element.style.backgroundRepeat = 'no-repeat';
  element.style.backgroundSize = 'contain';
  element.style.backgroundPosition = 'center bottom';
  element.style.cursor = 'pointer';
  element.style.transform = 'translateZ(0)';
  element.style.willChange = 'transform';
  element.style.filter = 'drop-shadow(0 8px 10px rgba(45, 32, 26, 0.18))';

  if (options.title) {
    element.title = options.title;
  }

  return element;
}

function getCartoonMarkerSvg(kind: CartoonMarkerKind, options: CartoonMarkerOptions): string {
  const palette = MARKER_PALETTES[kind];
  const size = options.size ?? 96;
  const height = Math.round(size * (MARKER_HEIGHT / MARKER_WIDTH));
  const live = options.live ?? false;
  const gradientId = `marker-gradient-${kind.toLowerCase()}-${live ? 'live' : 'base'}`;

  return `
    <svg xmlns="http://www.w3.org/2000/svg" width="${size}" height="${height}" viewBox="0 0 ${MARKER_WIDTH} ${MARKER_HEIGHT}" fill="none">
      <defs>
        <linearGradient id="${gradientId}" x1="17" y1="12" x2="54" y2="74" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stop-color="${palette.primary}" />
          <stop offset="100%" stop-color="${palette.secondary}" />
        </linearGradient>
      </defs>
      ${getLiveAuraSvg(palette.primary, live)}
      <ellipse cx="36" cy="79.5" rx="14" ry="5" fill="${hexToRgba(MARKER_OUTLINE, 0.17)}" />
      <circle cx="54.2" cy="16" r="4.2" fill="${hexToRgba('#ffffff', 0.7)}" />
      <path
        d="M36 6.4c-15.76 0-28.6 12.12-28.6 27.4 0 8.93 4.03 16.7 10.3 22 4.84 4.1 9.07 8.94 12.56 14.5a1.94 1.94 0 0 0 3.28 0c.95-1.52 1.91-2.96 2.9-4.32.99 1.36 1.95 2.8 2.9 4.32a1.94 1.94 0 0 0 3.28 0c3.49-5.56 7.72-10.4 12.56-14.5 6.27-5.3 10.3-13.07 10.3-22C64.6 18.52 51.76 6.4 36 6.4Z"
        fill="url(#${gradientId})"
        stroke="${MARKER_OUTLINE}"
        stroke-width="3"
        stroke-linejoin="round"
      />
      <path
        d="M20.5 18.4c3.62-5.1 8.88-7.89 15.79-8.37"
        stroke="${hexToRgba('#ffffff', 0.65)}"
        stroke-width="4"
        stroke-linecap="round"
      />
      <circle cx="26.7" cy="68.8" r="4.8" fill="#fffaf3" stroke="${MARKER_OUTLINE}" stroke-width="2.4" />
      <circle cx="45.3" cy="68.8" r="4.8" fill="#fffaf3" stroke="${MARKER_OUTLINE}" stroke-width="2.4" />
      <ellipse cx="36" cy="31.1" rx="17.4" ry="15.8" fill="${FACE_FILL}" stroke="${MARKER_OUTLINE}" stroke-width="2.8" />
      <path d="M25.9 24.2c1.53-1.18 3.19-1.68 4.99-1.49" stroke="${MARKER_OUTLINE}" stroke-width="1.8" stroke-linecap="round" />
      <path d="M46.1 24.2c-1.53-1.18-3.19-1.68-4.99-1.49" stroke="${MARKER_OUTLINE}" stroke-width="1.8" stroke-linecap="round" />
      <ellipse cx="29.8" cy="29.3" rx="3.1" ry="4.2" fill="${MARKER_OUTLINE}" />
      <ellipse cx="42.2" cy="29.3" rx="3.1" ry="4.2" fill="${MARKER_OUTLINE}" />
      <circle cx="30.8" cy="27.7" r="0.95" fill="#ffffff" />
      <circle cx="43.2" cy="27.7" r="0.95" fill="#ffffff" />
      <path
        d="M28.9 36.5c2.08 2.88 4.45 4.32 7.1 4.32 2.65 0 5.02-1.44 7.1-4.32"
        stroke="${MARKER_OUTLINE}"
        stroke-width="2.5"
        stroke-linecap="round"
      />
      <ellipse cx="36" cy="39.6" rx="3.15" ry="1.75" fill="${palette.blush}" opacity="0.92" />
      <circle cx="23.9" cy="34.7" r="2.6" fill="${palette.blush}" opacity="0.78" />
      <circle cx="48.1" cy="34.7" r="2.6" fill="${palette.blush}" opacity="0.78" />
      <path d="M52.1 23.9 53.6 26.8 56.7 27.3 54.4 29.4 54.9 32.3 52.1 30.8 49.3 32.3 49.8 29.4 47.5 27.3 50.6 26.8Z" fill="#fffaf3" opacity="0.95" />
      <circle cx="36" cy="53.9" r="11.3" fill="${palette.badge}" stroke="${MARKER_OUTLINE}" stroke-width="2.8" />
      ${getBadgeSvg(kind)}
      ${getLiveStatusDotSvg(palette.primary, live)}
    </svg>
  `.trim();
}

function getBadgeSvg(kind: CartoonMarkerKind): string {
  switch (kind) {
    case 'PLACE':
      return `
        <path d="M29.3 53h13.4l1.4 3.2H27.9l1.4-3.2Z" fill="#fffaf3" />
        <path d="M30.4 56.2h11.2v4.9H30.4Z" fill="#fffaf3" />
        <path d="M33.5 57.5v3.3M38.5 57.5v3.3" stroke="${MARKER_OUTLINE}" stroke-width="1.6" stroke-linecap="round" />
      `;
    case 'EVENT':
      return `
        <path
          d="m36 48.7 2.2 4.7 5.2.8-3.8 3.6.9 5.3-4.5-2.5-4.5 2.5.9-5.3-3.8-3.6 5.2-.8L36 48.7Z"
          fill="#fffaf3"
          stroke="${MARKER_OUTLINE}"
          stroke-width="1.2"
          stroke-linejoin="round"
        />
      `;
    case 'ACTIVITY':
      return `
        <path
          d="M40.4 48.7 32.5 56.8h4.4l-2.4 7.1 8.2-9.6H38l2.4-5.6Z"
          fill="#fffaf3"
          stroke="${MARKER_OUTLINE}"
          stroke-width="1.2"
          stroke-linejoin="round"
        />
      `;
    case 'ALERT':
      return `
        <rect x="34.2" y="49.2" width="3.6" height="9.1" rx="1.8" fill="#fffaf3" />
        <circle cx="36" cy="61.3" r="2.1" fill="#fffaf3" />
      `;
    case 'PERSON':
      return `
        <path
          d="M36 62.7c-4.9-3.1-7.4-5.9-7.4-8.4 0-2.22 1.72-3.88 3.93-3.88 1.54 0 2.88.74 3.47 2 .59-1.26 1.93-2 3.47-2 2.21 0 3.93 1.66 3.93 3.88 0 2.5-2.5 5.3-7.4 8.4Z"
          fill="#fffaf3"
          stroke="${MARKER_OUTLINE}"
          stroke-width="1.2"
          stroke-linejoin="round"
        />
      `;
    case 'LOCATION':
      return `
        <path
          d="M36 49.8c-3.25 0-5.85 2.6-5.85 5.82 0 4.29 5.85 9.58 5.85 9.58s5.85-5.29 5.85-9.58c0-3.22-2.6-5.82-5.85-5.82Z"
          fill="#fffaf3"
          stroke="${MARKER_OUTLINE}"
          stroke-width="1.2"
          stroke-linejoin="round"
        />
        <circle cx="36" cy="55.6" r="2.15" fill="${MARKER_OUTLINE}" />
      `;
    default:
      return '';
  }
}

function getLiveAuraSvg(color: string, live: boolean): string {
  if (!live) {
    return '';
  }

  return `
    <ellipse cx="36" cy="42" rx="22.5" ry="28" fill="${hexToRgba(color, 0.16)}" />
    <ellipse cx="36" cy="42" rx="26.5" ry="32" fill="none" stroke="${hexToRgba(color, 0.2)}" stroke-width="5.5" />
    <ellipse cx="36" cy="42" rx="19.5" ry="24.5" fill="none" stroke="${hexToRgba('#ffffff', 0.4)}" stroke-width="2" />
    <ellipse cx="36" cy="42" rx="14.2" ry="18.5" fill="${hexToRgba('#ffffff', 0.06)}" />
  `;
}

function getLiveStatusDotSvg(color: string, live: boolean): string {
  if (!live) {
    return '';
  }

  return `
    <circle cx="52" cy="17" r="7.1" fill="${hexToRgba(color, 0.22)}" />
    <circle cx="52" cy="17" r="5.9" fill="#fffaf3" stroke="${MARKER_OUTLINE}" stroke-width="2" />
    <circle cx="52" cy="17" r="3.15" fill="${color}" />
    <circle cx="53.1" cy="15.8" r="0.9" fill="#ffffff" />
  `;
}

function hexToRgba(hex: string, alpha: number): string {
  const normalized = hex.replace('#', '');
  const red = Number.parseInt(normalized.slice(0, 2), 16);
  const green = Number.parseInt(normalized.slice(2, 4), 16);
  const blue = Number.parseInt(normalized.slice(4, 6), 16);

  return `rgba(${red}, ${green}, ${blue}, ${alpha})`;
}
