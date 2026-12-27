const mongoose = require('mongoose');

const DestinationSchema = new mongoose.Schema({
  id: { type: String, required: true, unique: true },
  name: { type: String, required: true },
  hindiName: { type: String, default: '' },
  slug: { type: String, default: '' },
  description: { type: String, default: '' },
  shortDescription: { type: String, default: '' },
  location: { type: String, required: true },
  district: { type: String, required: true },
  state: { type: String, default: 'Jharkhand' },
  imageUrl: { type: String, default: '' },
  category: {
    type: String,
    enum: ['WATERFALL', 'WILDLIFE', 'SCENIC_VALLEY', 'CULTURAL_TRIBAL', 'SPIRITUAL'],
    default: 'SCENIC_VALLEY',
  },
  bestTime: { type: String, default: '' },
  entryFee: { type: String, default: '' },
  suggestedDuration: { type: String, default: '' },
  highlights: [{ type: String }],
  activities: [{ type: String }],
  responsibleTourismTips: [{ type: String }],
  rating: { type: Number, default: 4.8 },
  reviewsCount: { type: Number, default: 0 },
  isActive: { type: Boolean, default: true },
}, {
  timestamps: true,
  toJSON: { virtuals: true },
});

DestinationSchema.index({ district: 1 });
DestinationSchema.index({ category: 1 });

module.exports = mongoose.model('Destination', DestinationSchema);
