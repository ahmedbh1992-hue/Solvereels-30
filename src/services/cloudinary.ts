import { optimizeCloudinaryVideoUrl } from '../types/models';

const CLOUD_NAME = 'cp6ha2oq';
const UPLOAD_PRESET = 'solvereels_preset';

export async function uploadToCloudinary(
  file: File,
  isVideo: boolean,
  onProgress?: (percent: number) => void
): Promise<string> {
  onProgress?.(25);

  const uploadUrl = `https://api.cloudinary.com/v1_1/${CLOUD_NAME}/auto/upload`;
  const formData = new FormData();
  formData.append('file', file);
  formData.append('upload_preset', UPLOAD_PRESET);

  console.log('[Cloudinary Upload] URL:', uploadUrl);
  console.log(
    '[Cloudinary Upload] FormData entries:',
    Array.from(formData.entries()).map(([key, value]) =>
      value instanceof File
        ? [key, { name: value.name, type: value.type, size: value.size }]
        : [key, value]
    )
  );

  const res = await fetch(uploadUrl, {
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
