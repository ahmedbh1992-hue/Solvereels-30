import {
  CLOUDINARY_CLOUD_NAME,
  CLOUDINARY_UPLOAD_PRESET,
  optimizeCloudinaryVideoUrl,
} from '../types/models';

export const CLOUDINARY_CONFIG = {
  cloudName: CLOUDINARY_CLOUD_NAME, // 'cp6ha2oq'
  uploadPreset: CLOUDINARY_UPLOAD_PRESET, // 'solvereels_preset'
} as const;

export async function uploadToCloudinary(
  file: File,
  isVideo: boolean,
  onProgress?: (percent: number) => void
): Promise<string> {
  const resourceType = isVideo ? 'video' : 'image';
  const endpoint = `https://api.cloudinary.com/v1_1/${CLOUDINARY_CONFIG.cloudName}/${resourceType}/upload`;

  const formData = new FormData();
  formData.append('upload_preset', CLOUDINARY_CONFIG.uploadPreset);
  formData.append('file', file);

  return new Promise<string>((resolve, reject) => {
    const xhr = new XMLHttpRequest();
    xhr.open('POST', endpoint);

    xhr.upload.onprogress = (evt) => {
      if (evt.lengthComputable && onProgress) {
        onProgress(Math.min(98, Math.round((evt.loaded / evt.total) * 100)));
      }
    };

    xhr.onload = () => {
      try {
        const json = JSON.parse(xhr.responseText || '{}');
        if (xhr.status >= 200 && xhr.status < 300 && json.secure_url) {
          onProgress?.(100);
          const url = String(json.secure_url);
          resolve(isVideo ? optimizeCloudinaryVideoUrl(url) : url);
        } else {
          reject(new Error(json?.error?.message || `Cloudinary upload failed (HTTP ${xhr.status})`));
        }
      } catch {
        reject(new Error(`Cloudinary upload failed (HTTP ${xhr.status})`));
      }
    };

    xhr.onerror = () => reject(new Error('Network error while uploading to Cloudinary'));
    xhr.send(formData);
  });
}

export function validateVideoDuration(file: File, maxSeconds = 30): Promise<number> {
  return new Promise((resolve, reject) => {
    const video = document.createElement('video');
    video.preload = 'metadata';
    const objUrl = URL.createObjectURL(file);
    video.src = objUrl;
    video.onloadedmetadata = () => {
      URL.revokeObjectURL(objUrl);
      const sec = Math.ceil(video.duration || 0);
      if (sec > maxSeconds) {
        reject(new Error(`Video must be ${maxSeconds} seconds or shorter (selected: ${sec}s)`));
      } else {
        resolve(Math.max(1, sec));
      }
    };
    video.onerror = () => {
      URL.revokeObjectURL(objUrl);
      resolve(15);
    };
  });
}
