const { body, param } = require('express-validator');

exports.hewanIdParam = [
  param('id')
    .isInt({ min: 1 }).withMessage('ID hewan harus berupa bilangan bulat positif')
];

exports.createHewan = [
  body('nama')
    .trim()
    .notEmpty().withMessage('Nama hewan wajib diisi')
    .isLength({ max: 100 }).withMessage('Nama hewan maksimal 100 karakter'),
  body('jenis')
    .trim()
    .notEmpty().withMessage('Jenis hewan wajib diisi')
    .isLength({ max: 100 }).withMessage('Jenis hewan maksimal 100 karakter'),
  body('harga')
    .notEmpty().withMessage('Harga wajib diisi')
    .isInt({ min: 1 }).withMessage('Harga harus berupa angka lebih dari 0'),
  body('tanggal_lahir')
    .optional({ nullable: true, checkFalsy: true })
    .isDate({ format: 'YYYY-MM-DD', strictMode: true })
    .withMessage('Format tanggal lahir harus YYYY-MM-DD'),
  body('status')
    .optional({ nullable: true, checkFalsy: true })
    .isIn(['tersedia', 'terjual'])
    .withMessage('Status harus tersedia atau terjual')
];

exports.updateHewan = [
  ...exports.hewanIdParam,
  body('nama')
    .optional()
    .trim()
    .notEmpty().withMessage('Nama hewan tidak boleh kosong')
    .isLength({ max: 100 }).withMessage('Nama hewan maksimal 100 karakter'),
  body('jenis')
    .optional()
    .trim()
    .notEmpty().withMessage('Jenis hewan tidak boleh kosong')
    .isLength({ max: 100 }).withMessage('Jenis hewan maksimal 100 karakter'),
  body('harga')
    .optional()
    .isInt({ min: 1 }).withMessage('Harga harus berupa angka lebih dari 0'),
  body('tanggal_lahir')
    .optional({ nullable: true, checkFalsy: true })
    .isDate({ format: 'YYYY-MM-DD', strictMode: true })
    .withMessage('Format tanggal lahir harus YYYY-MM-DD'),
  body('status')
    .optional()
    .isIn(['tersedia', 'terjual'])
    .withMessage('Status harus tersedia atau terjual')
];
