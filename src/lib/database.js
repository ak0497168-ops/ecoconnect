import mongoose from 'mongoose';

export const MONGODB_URI = 'mongodb+srv://yt:mA67qTIjK5DsOvag@yt-backend.ddm7gm5.mongodb.net/ecoconnect?retryWrites=true&w=majority';
export const JWT_SECRET = '20f4988563f21dca217d269b944baae6';
export const IMAGEKIT_URL_ENDPOINT = 'https://ik.imagekit.io/xtleebdk5z';
export const IMAGEKIT_PUBLIC_KEY = 'public_ep8QSuNjewhrBgrvYoljQZlY+LQ=';
export const IMAGEKIT_PRIVATE_KEY = 'private_RVZb3hJ8aLlxj6HitlumhQw6kyQ=';

export async function connectMongoose() {
  if (mongoose.connection.readyState === 1) {
    return mongoose.connection;
  }
  return mongoose.connect(MONGODB_URI);
}
