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
  onProgress?.(25);

  const formData = new FormData();
  formData.append('file', file);
  formData.append('upload_preset', 'solvereels_preset');

  const res = await fetch('https://api.cloudinary.com/v1_1/cp6ha2oq/auto/upload', {
    method: 'POST',
    body: formData,
  });

  const data = await res.json();
  if (!res.ok) {
    throw new Error(data.error?.message || 'Upload failed');
  }

  const uploadedUrl = data.secure_url;
  if (!uploadedUrl || typeof uploadedUrl !== 'string') {
    throw new Error('Upload failed: missing secure_url');
  }

  onProgress?.(100);
  return isVideo ? optimizeCloudinaryVideoUrl(uploadedUrl) : uploadedUrl;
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
