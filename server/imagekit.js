const ImageKit = require('imagekit');

const IMAGEKIT_URL_ENDPOINT = process.env.IMAGEKIT_URL_ENDPOINT || 'https://ik.imagekit.io/xtleebdk5z';
const IMAGEKIT_PUBLIC_KEY = process.env.IMAGEKIT_PUBLIC_KEY || 'public_ep8QSuNjewhrBgrvYoljQZlY+LQ=';
const IMAGEKIT_PRIVATE_KEY = process.env.IMAGEKIT_PRIVATE_KEY || 'private_RVZb3hJ8aLlxj6HitlumhQw6kyQ=';

const imagekit = new ImageKit({
  publicKey: IMAGEKIT_PUBLIC_KEY,
  privateKey: IMAGEKIT_PRIVATE_KEY,
  urlEndpoint: IMAGEKIT_URL_ENDPOINT,
});

async function uploadImage({ file, fileName, folder = '/ecoconnect', tags = [] }) {
  try {
    const response = await imagekit.upload({
      file, // Base64 string, URL, or Buffer
      fileName: fileName || `img_${Date.now()}`,
      folder,
      tags,
      useUniqueFileName: true,
    });
    return response;
  } catch (error) {
    console.error('[ImageKit] Upload error:', error);
    throw error;
  }
}

function getAuthParams() {
  return imagekit.getAuthenticationParameters();
}

module.exports = {
  imagekit,
  uploadImage,
  getAuthParams,
  IMAGEKIT_URL_ENDPOINT,
  IMAGEKIT_PUBLIC_KEY,
};
