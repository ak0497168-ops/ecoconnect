const mongoose = require('mongoose');

const TourismPackageItemSchema = new mongoose.Schema({
  id: { type: String, required: true },
  packageId: { type: String, required: true },
  category: { type: String, required: true },
  itemName: { type: String, required: true },
  description: { type: String, default: '' },
  quantity: { type: Number, default: 1 },
  unitPrice: { type: Number, required: true },
  totalPrice: { type: Number, required: true },
  location: { type: String, default: '' },
  providerName: { type: String, default: '' },
  imageUrl: { type: String, default: '' },
});

const TourismPackageSchema = new mongoose.Schema({
  id: { type: String, required: true, unique: true },
  requestId: { type: String, required: true, unique: true },
  guideId: { type: String, required: true },
  guideName: { type: String, required: true },
  touristId: { type: String, default: '' },
  touristName: { type: String, default: 'Tourist' },
  destinationId: { type: String, required: true },
  destinationName: { type: String, required: true },
  travelDate: { type: String, required: true },
  touristsCount: { type: Number, default: 2 },
  duration: { type: String, default: '1 Full Day' },
  pickupLocation: { type: String, default: 'Ranchi' },
  dropLocation: { type: String, default: 'Ranchi' },
  items: [TourismPackageItemSchema],
  subtotal: { type: Number, default: 0 },
  processingFeePercentage: { type: Number, default: 8.0 },
  processingFeeAmount: { type: Number, default: 0 },
  finalTotal: { type: Number, default: 0 },
  status: {
    type: String,
    enum: ['DRAFT', 'FINALIZED', 'PAYMENT_PENDING', 'PAID', 'COMPLETED'],
    default: 'DRAFT',
  },
  finalizedAt: { type: String, default: '' },
  createdAt: { type: String, default: () => new Date().toISOString().split('T')[0] },
}, {
  timestamps: true,
});

module.exports = mongoose.model('TourismPackage', TourismPackageSchema);
