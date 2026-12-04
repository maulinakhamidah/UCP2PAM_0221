const { Op } = require('sequelize');
const { db } = require('../models');

class HewanService {
  static async create(payload) {
    const t = await db.sequelize.transaction();
    try {
      const cleanPayload = {
        nama: payload.nama,
        jenis: payload.jenis,
        harga: Number(payload.harga),
        tanggal_lahir: payload.tanggal_lahir || null,
        status: payload.status || 'tersedia'
      };
      const hewan = await db.Hewan.create(cleanPayload, { transaction: t });

      await t.commit();
      return hewan;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  static async getAll({ search, status, jenis } = {}) {
    const where = {};

    if (search && String(search).trim() !== '') {
      const keyword = `%${String(search).trim()}%`;
      where[Op.or] = [
        { nama: { [Op.like]: keyword } },
        { jenis: { [Op.like]: keyword } }
      ];
    }

    if (status && ['tersedia', 'terjual'].includes(String(status).toLowerCase())) {
      where.status = String(status).toLowerCase();
    }

    if (jenis && String(jenis).trim() !== '') {
      where.jenis = { [Op.like]: `%${String(jenis).trim()}%` };
    }

    return await db.Hewan.findAll({
      where,
      order: [['createdAt', 'DESC']]
    });
  }

  static async getById(id, transaction = null) {
    const hewan = await db.Hewan.findByPk(id, { transaction });
    if (!hewan) {
      const err = new Error('Hewan tidak ditemukan');
      err.statusCode = 404;
      throw err;
    }
    return hewan;
  }

  static async update(id, payload) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await this.getById(id, t);

      const updates = {};
      if (payload.nama !== undefined) updates.nama = payload.nama;
      if (payload.jenis !== undefined) updates.jenis = payload.jenis;
      if (payload.harga !== undefined) updates.harga = Number(payload.harga);
      if (payload.tanggal_lahir !== undefined) {
        updates.tanggal_lahir = payload.tanggal_lahir || null;
      }
      if (payload.status !== undefined) updates.status = payload.status;

      const updatedHewan = await hewan.update(updates, { transaction: t });

      await t.commit();
      return updatedHewan;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  static async delete(id) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await this.getById(id, t);
      await hewan.destroy({ transaction: t });

      await t.commit();
      return { message: 'Data hewan berhasil dihapus' };
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }
}

module.exports = HewanService;
