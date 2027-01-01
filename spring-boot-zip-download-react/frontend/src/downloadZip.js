import axios from 'axios';

export const api = axios.create({ baseURL: 'http://localhost:8080' });

export async function downloadZip(names) {
  const params = new URLSearchParams(names.map((name) => ['names', name]));
  try {
    const response = await api.get('/api/reports/zip', { params, responseType: 'blob' });
    saveFile(response.data, fileNameFrom(response.headers['content-disposition']));
  } catch (error) {
    throw new Error(await reasonFrom(error), { cause: error });
  }
}

export function fileNameFrom(header, fallback = 'download.zip') {
  // filename* holds the real name, filename only an ASCII copy of it
  const encoded = header?.match(/filename\*=UTF-8''([^;]+)/i);
  if (encoded) return decodeURIComponent(encoded[1]);
  const plain = header?.match(/filename="?([^";]+)"?/i);
  return plain ? plain[1] : fallback;
}

// responseType: 'blob' applies to errors too, so the JSON arrives inside a Blob
async function reasonFrom(error) {
  if (!error.response) return 'The download was interrupted. Please try again.';
  try {
    return JSON.parse(await error.response.data.text()).detail;
  } catch {
    return `Download failed (HTTP ${error.response.status})`;
  }
}

function saveFile(blob, fileName) {
  const url = URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = fileName;
  link.click();
  setTimeout(() => URL.revokeObjectURL(url), 1000); // free the memory once the save has started
}
