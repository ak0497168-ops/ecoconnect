const mongoose = require('mongoose');

const GuideSchema = new mongoose.Schema({
  id: { type: String, required: true, unique: true },
  userId: { type: mongoose.Schema.Types.ObjectId, ref: 'User' },
  name: { type: String, required: true },
  hindiName: { type: String, default: '' },
  location: { type: String, required: true },
  district: { type: String, required: true },
  bio: { type: String, default: '' },
  about: { type: String, default: '' },
  experienceYears: { type: Number, default: 1 },
  languages: [{ type: String }],
  specialization: { type: String, default: 'Local Nature & Culture' },
  services: [{ type: String }],
  pricePerDay: { type: Number, default: 800 },
  verificationStatus: {
    type: String,
    enum: ['pending', 'verified', 'rejected'],
    default: 'pending',
  },
  isDemo: { type: Boolean, default: false },
  rating: { type: Number, default: 4.9 },
  totalReviews: { type: Number, default: 0 },
  photoUrl: { type: String, default: '' },
  contactPhonePlaceholder: { type: String, default: '' },
  destinationIds: [{ type: String }],
  isAvailable: { type: Boolean, default: true },
}, {
  timestamps: true,
  toJSON: { virtuals: true },
});

GuideSchema.index({ district: 1 });
GuideSchema.index({ verificationStatus: 1 });

module.exports = mongoose.model('Guide', GuideSchema);
