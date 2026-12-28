/**
 * Utility for compressing and handling image files and mobile camera photos.
 * Keeps image quality crisp while compressing payload size (~40KB - 90KB)
 * so localStorage never exceeds browser storage limits.
 */

export const compressImage = (
  file: File,
  maxWidth = 960,
  maxHeight = 960,
  quality = 0.75
): Promise<string> => {
  return new Promise((resolve, reject) => {
    if (!file.type.startsWith('image/')) {
      reject(new Error('File yang dipilih bukan merupakan format gambar valid.'));
      return;
    }

    const objectUrl = URL.createObjectURL(file);
    const img = new Image();
    img.decoding = 'async';

    const cleanup = () => {
      URL.revokeObjectURL(objectUrl);
    };

    img.onerror = () => {
      cleanup();
      reject(new Error('Gagal memuat elemen gambar.'));
    };

    img.onload = () => {
      try {
        let width = img.naturalWidth || img.width;
        let height = img.naturalHeight || img.height;

        // Calculate aspect-ratio preserving dimensions
        if (width > height) {
          if (width > maxWidth) {
            height = Math.round((height * maxWidth) / width);
            width = maxWidth;
          }
        } else if (height > maxHeight) {
          width = Math.round((width * maxHeight) / height);
          height = maxHeight;
        }

        const canvas = document.createElement('canvas');
        canvas.width = Math.max(1, width);
        canvas.height = Math.max(1, height);

        const ctx = canvas.getContext('2d');
        if (!ctx) {
          cleanup();
          const reader = new FileReader();
          reader.onerror = () => reject(new Error('Gagal membaca file gambar.'));
          reader.onload = ev => resolve(ev.target?.result as string);
          reader.readAsDataURL(file);
          return;
        }

        ctx.drawImage(img, 0, 0, canvas.width, canvas.height);
        const compressedDataUrl = canvas.toDataURL('image/jpeg', quality);

        // Immediately release mobile GPU/RAM backing store
        canvas.width = 0;
        canvas.height = 0;
        cleanup();

        resolve(compressedDataUrl);
      } catch (err) {
        cleanup();
        reject(err instanceof Error ? err : new Error('Gagal memproses gambar.'));
      }
    };

    img.src = objectUrl;
  });
};

/**
 * Format bytes into human readable string (e.g. 84.5 KB)
 */
export const formatFileSize = (base64String: string): string => {
  if (!base64String) return '0 B';
  const stringLength = base64String.length - (base64String.indexOf(',') + 1);
  const sizeInBytes = 4 * Math.ceil(stringLength / 3) * 0.5624896334383;
  if (sizeInBytes < 1024) return `${Math.round(sizeInBytes)} B`;
  return `${(sizeInBytes / 1024).toFixed(1)} KB`;
};

/**
 * Converts a base64 / dataURL string into a standard native File object
 * for Web Share API or download.
 */
export const dataUrlToFile = (dataUrl: string, filename: string): File => {
  const arr = dataUrl.split(',');
  const mime = arr[0].match(/:(.*?);/)?.[1] || 'image/jpeg';
  const bstr = atob(arr[1]);
  let n = bstr.length;
  const u8arr = new Uint8Array(n);
  while (n--) {
    u8arr[n] = bstr.charCodeAt(n);
  }
  return new File([u8arr], filename, { type: mime });
};

/**
 * Programmatically downloads a dataUrl image to the device
 */
export const downloadDataUrl = (dataUrl: string, filename: string): void => {
  try {
    const a = document.createElement('a');
    a.href = dataUrl;
    a.download = filename;
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
  } catch (err) {
    console.warn('Gagal mendownload gambar:', err);
  }
};

/**
 * Compresses multiple files in parallel
 */
export const compressMultipleImages = async (
  files: FileList | File[],
  maxWidth = 960,
  maxHeight = 960,
  quality = 0.78
): Promise<string[]> => {
  const fileArray = Array.from(files).filter(f => f.type.startsWith('image/'));
  const results: string[] = [];
  for (const file of fileArray) {
    try {
      const compressed = await compressImage(file, maxWidth, maxHeight, quality);
      results.push(compressed);
    } catch (err) {
      console.warn('Gagal mengompres salah satu foto:', err);
    }
  }
  return results;
};
