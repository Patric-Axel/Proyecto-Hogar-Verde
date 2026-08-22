export const API_BASE_URL = '/api/v1';
export const IMAGE_BASE_URL = '/img';

export function productImage(file?: string): string {
  return `${IMAGE_BASE_URL}/${file || 'aloe-vera.png'}`;
}
