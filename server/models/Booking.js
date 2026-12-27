const mongoose = require('mongoose');

const GuideBookingRequestSchema = new mongoose.Schema({
  id: { type: String, required: true, unique: true }, // Format: 2026-ECO-xxxx
  touristId: { type: String, default: '' },
  touristName: { type: String, required: true },
  guideId: { type: String, required: true },
  guideName: { type: String, required: true },
  destinationId: { type: String, required: true },
  destinationName: { type: String, required: true },
  travelDate: { type: String, required: true },
  numberOfTourists: { type: Number, default: 1 },
  duration: { type: String, default: '1 Full Day' },
  preferredLanguage: { type: String, default: 'Hindi' },
  contactNumber: { type: String, required: true },
  specialRequirements: { type: String, default: '' },
  estimatedCost: { type: Number, required: true },
  status: {
    type: String,
    enum: ['pending', 'accepted', 'rejected', 'cancelled', 'completed'],
    default: 'pending',
  },
  createdAt: { type: String, default: () => new Date().toISOString() },
}, {
  timestamps: true,
  toJSON: { virtuals: true },
});

GuideBookingRequestSchema.index({ guideId: 1 });
GuideBookingRequestSchema.index({ touristId: 1 });
GuideBookingRequestSchema.index({ status: 1 });

module.exports = mongoose.model('GuideBookingRequest', GuideBookingRequestSchema);
