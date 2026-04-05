/** Returns the brand color for a given entity type. */
export function getEntityColor(type: string | undefined): string {
  switch (type?.toLowerCase()) {
    case 'place':
    case 'places': return '#2e7d32';
    case 'event':
    case 'events': return '#7b1fa2';
    case 'activity':
    case 'activities': return '#00897b';
    case 'product':
    case 'products': return '#f57c00';
    case 'service':
    case 'services': return '#4a90e2';
    case 'service_provider': return '#c0392b';
    case 'announcement':
    case 'announcements': return '#c62828';
    case 'person':
    case 'persons': return '#1976d2';
    default: return '#f99c57';
  }
}

/** Returns the placeholder gradient for a given entity type. */
export function getEntityGradient(type: string | undefined): string {
  switch (type?.toLowerCase()) {
    case 'place':
    case 'places': return 'linear-gradient(135deg, #e8f5e9, #c8e6c9)';
    case 'event':
    case 'events': return 'linear-gradient(135deg, #f3e5f5, #e1bee7)';
    case 'activity':
    case 'activities': return 'linear-gradient(135deg, #e0f2f1, #b2dfdb)';
    case 'product':
    case 'products': return 'linear-gradient(135deg, #fff3e0, #ffe0b2)';
    case 'service':
    case 'services': return 'linear-gradient(135deg, #e8f0fb, #c8d8f5)';
    case 'service_provider': return 'linear-gradient(135deg, #ffebee, #ffcdd2)';
    case 'announcement':
    case 'announcements': return 'linear-gradient(135deg, #ffebee, #ffcdd2)';
    case 'person':
    case 'persons': return 'linear-gradient(135deg, #e3f2fd, #bbdefb)';
    default: return 'linear-gradient(135deg, #fef3ea, #fde8d0)';
  }
}
