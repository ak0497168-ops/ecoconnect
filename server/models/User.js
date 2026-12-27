const mongoose = require('mongoose');

const UserSchema = new mongoose.Schema({
  fullName: { type: String, required: true, trim: true },
  email: { type: String, trim: true, lowercase: true, default: '' },
  phone: { type: String, required: true, trim: true },
  password: { type: String, required: true },
  role: {
    type: String,
    enum: ['tourist', 'guide', 'admin', 'homestay', 'artisan', 'food_provider', 'transport_provider'],
    default: 'tourist',
  },
  district: { type: String, default: 'Ranchi' },
  village: { type: String, default: '' },
  language: { type: String, default: 'en' },
  profilePhoto: { type: String, default: '' },
  verificationStatus: {
    type: String,
    enum: ['pending', 'verified', 'rejected'],
    default: 'verified',
  },
}, {
  timestamps: true,
  toJSON: {
    virtuals: true,
    transform: (doc, ret) => {
      ret.id = ret._id.toString();
      delete ret.password;
      return ret;
    },
  },
});

UserSchema.index({ email: 1 });
UserSchema.index({ phone: 1 });
UserSchema.index({ role: 1 });

module.exports = mongoose.model('User', UserSchema);
