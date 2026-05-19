package Controller.Beasiswa;

import Model.Beasiswa.ModelBeasiswa;
import Model.Beasiswa.ModelBeasiswa.Beasiswa;
import View.Beasiswa.ViewData;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;
import java.util.List;

public class ControllerBeasiswa {

    private final ViewData view;

    public ControllerBeasiswa(ViewData view) {
        this.view = view;
        initActionListeners();
        loadTable();
    }

  

    private void initActionListeners() {
        view.btnAdd.addActionListener(e -> handleAdd());
        view.btnUpdate.addActionListener(e -> handleUpdate());
        view.btnDelete.addActionListener(e -> handleDelete());
        view.btnClear.addActionListener(e -> clearFields());
    }

    // ==================== HANDLERS ====================

    private void handleAdd() {
        try {
            String nama       = getNama();
            String jalur      = getJalur();
            double ipk        = getNilai(view.tfIpk, "IPK");
            double portofolio = getNilai(view.tfPortofolio, "Portofolio");
            double wawancara  = getNilai(view.tfWawancara, "Wawancara");

            ModelBeasiswa.create(nama, jalur, ipk, portofolio, wawancara);
            JOptionPane.showMessageDialog(view, "Data berhasil ditambahkan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            loadTable();

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(view, ex.getMessage(), "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(view, "Gagal menambahkan data:\n" + ex.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleUpdate() {
        try {
            if (view.tfId.getText().isEmpty()) {
                JOptionPane.showMessageDialog(view, "Pilih data dari tabel terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int    id         = Integer.parseInt(view.tfId.getText());
            String nama       = getNama();
            String jalur      = getJalur();
            double ipk        = getNilai(view.tfIpk, "IPK");
            double portofolio = getNilai(view.tfPortofolio, "Portofolio");
            double wawancara  = getNilai(view.tfWawancara, "Wawancara");

            ModelBeasiswa.update(id, nama, jalur, ipk, portofolio, wawancara);
            JOptionPane.showMessageDialog(view, "Data berhasil diperbarui!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            loadTable();

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(view, ex.getMessage(), "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(view, "Gagal memperbarui data:\n" + ex.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDelete() {
        try {
            if (view.tfId.getText().isEmpty()) {
                JOptionPane.showMessageDialog(view, "Pilih data dari tabel terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int konfirmasi = JOptionPane.showConfirmDialog(
                view,
                "Yakin ingin menghapus data ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
            );

            if (konfirmasi == JOptionPane.YES_OPTION) {
                int id = Integer.parseInt(view.tfId.getText());
                ModelBeasiswa.delete(id);
                JOptionPane.showMessageDialog(view, "Data berhasil dihapus!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                clearFields();
                loadTable();
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(view, "Gagal menghapus data:\n" + ex.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    
    public void loadTable() {
        try {
            List<Beasiswa> list = ModelBeasiswa.readAll();

            String[] columns = {"ID", "Nama", "Jalur", "IPK", "Portofolio", "Wawancara", "Nilai Akhir", "Status"};
            DefaultTableModel model = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int col) {
                    return false; // Tabel tidak bisa diedit langsung
                }
            };

            for (Beasiswa b : list) {
                model.addRow(new Object[]{
                    b.getId(),
                    b.getNama(),
                    b.getJalur(),
                    b.getIpk(),
                    b.getPortofolio(),
                    b.getWawancara(),
                    b.getNilaiAkhir(),
                    b.getStatus()
                });
            }

            view.table.setModel(model);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(view, "Gagal memuat data:\n" + ex.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

 
    private void clearFields() {
        view.tfId.setText("");
        view.tfNama.setText("");
        view.cbJalur.setSelectedIndex(0);
        view.tfIpk.setText("");
        view.tfPortofolio.setText("");
        view.tfWawancara.setText("");
    }

  
    private String getNama() {
        String nama = view.tfNama.getText().trim();
        if (nama.isEmpty()) {
            throw new IllegalArgumentException("Nama pendaftar tidak boleh kosong!");
        }
        return nama;
    }

    private String getJalur() {
        return view.cbJalur.getSelectedItem().toString();
    }

    
    private double getNilai(JTextField tf, String label) {
        String teks = tf.getText().trim();
        if (teks.isEmpty()) {
            throw new IllegalArgumentException("Nilai " + label + " tidak boleh kosong!");
        }
        double nilai;
        try {
            nilai = Double.parseDouble(teks);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Nilai " + label + " harus berupa angka!");
        }
        if (nilai < 0 || nilai > 100) {
            throw new IllegalArgumentException("Nilai " + label + " harus antara 0 dan 100!");
        }
        return nilai;
    }
}