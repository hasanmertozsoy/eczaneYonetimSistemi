package eczane;

import javax.swing.*;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.io.*;
import java.net.URL;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.regex.Pattern;
import java.awt.event.FocusEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class EczaneYönetimSistemi extends JFrame {

	private static final long serialVersionUID = 1L;

	static class Medicine {
		String name;
		int quantity;
		String unitPrice;
		String expiryDate;
		double dose;
		String type;
		String barcode;

		public Medicine(String name, int quantity, String unitPrice, String expiryDate, double dose, String type,
				String barcode) {
			this.name = name;
			this.quantity = quantity;
			this.unitPrice = unitPrice;
			this.expiryDate = expiryDate;
			this.dose = dose;
			this.type = type;
			this.barcode = barcode;
		}
	}

	private final List<Medicine> medicineList = new ArrayList<>();
	private final DefaultTableModel medicineTableModel;
	private final JTextField nameField;
	private final JTextField quantityField;
	private final JTextField priceField;
	private final JTextField expiryField;
	private final JTextField doseField;
	private final JTextField firmField;
	private final JTextField barcodeField;
	private final JLabel percentageLabel;
	private final JButton deleteButton;
	private final JButton editButton;

	private final File dataFile = new File("data.hmn");

	public EczaneYönetimSistemi() {// Kurucu Method
		super("Eczane Stok Yönetimi");
		setBackground(new Color(181, 255, 240));

		URL iconURL = getClass().getResource("icon.png");
		if (iconURL != null) {
			Image icon = Toolkit.getDefaultToolkit().getImage(iconURL);
			setIconImage(icon);
		}

		setFont(new Font("Bookman Old Style", Font.PLAIN, 16));

		JTabbedPane tabbedPane = new JTabbedPane();
		tabbedPane.setFont(new Font("Bookman Old Style", Font.BOLD, 16));

		JPanel ilacPanel = new JPanel(new BorderLayout());
		ilacPanel.setBackground(new Color(240, 240, 240));

		JPanel inputPanel = new JPanel(new GridLayout(8, 2, 10, 10));
		inputPanel.setBorder(BorderFactory.createTitledBorder("İLAÇ BİLGİLERİ"));
		inputPanel.setBackground(new Color(208, 255, 234));

		nameField = createValidatedTextField("[A-Za-z]+", "Sadece harflerden oluşmalıdır.", text -> {
			if (text.length() >= 25) {
				throw new IllegalArgumentException("İlaç İsmi en fazla 25 karakter uzunluğunda olabilir.");
			}
			return text.toUpperCase();
		});

		quantityField = createValidatedTextField("\\d+", "Minimum 1, Maksimum 50 adete izin verilmektedir.", text -> {
			int value = Integer.parseInt(text);
			if (value <= 0 || value > 50) {
				throw new IllegalArgumentException("Minimum 1, Maksimum 50 adete izin verilmektedir.");
			}
			return text;
		});

		priceField = createValidatedTextField("^(?!0$)(?!0,)(?!0+$)(?!,.*)(?!.*,$)(?!.*,,)[1-9][0-9]*(,[0-9]+)?$",
				"Geçerli bir fiyat giriniz.", text -> {
					String value = text;
					if (value.length() > 6) {
						throw new IllegalArgumentException("Fiyat 0 ile 1,000,000 arasında olmalıdır.");
					}
					return text;
				});

		expiryField = createValidatedTextField("[0-9]{2}.[0-9]{2}.[0-9]{4}",
				"Mevcut sistem tarihi ile 01.01.2030 arasında geçerli bir tarih giriniz (gg.aa.yyyy).", text -> {
					SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
					sdf.setLenient(false);
					try {
						Date inputDate = sdf.parse(text);
						Date currentDate = new Date();
						Date limitDate = sdf.parse("01.01.2030");

						if (inputDate.before(currentDate) || inputDate.after(limitDate)) {
							throw new IllegalArgumentException(
									"Tarih mevcut sistem tarihi ile 01.01.2030 arasında olmalıdır.");
						}

						return text;
					} catch (ParseException e) {
						throw new IllegalArgumentException("Geçerli bir tarih giriniz (gg.aa.yyyy).");
					}
				});

		doseField = createValidatedTextField("\\d+(\\.\\d+)?", "[1,1000] arasında bir değer giriniz.", text -> {
			double value = Double.parseDouble(text);
			if (value <= 0 || value > 1000) {
				throw new IllegalArgumentException("Doz [1,1000] arasında olmalıdır.");
			}
			return text;
		});

		firmField = createValidatedTextField("[A-Za-z]+", "Sadece harflerden oluşmalıdır.", text -> {
			if (text.length() > 25) {
				throw new IllegalArgumentException("Firma adı en fazla 25 karakter uzunluğunda olabilir.");
			}
			return text.toUpperCase();
		});

		barcodeField = createValidatedTextField2("\\d{13}", "13 haneli bir barkod giriniz.", nameField, firmField,
				priceField);

		JLabel label = new JLabel("Barkod Numarası:");
		label.setFont(new Font("Bookman Old Style", Font.BOLD, 16));
		inputPanel.add(label);
		inputPanel.add(barcodeField);

		JLabel label_2 = new JLabel("Miktarı (Adet):");
		label_2.setFont(new Font("Bookman Old Style", Font.BOLD, 16));
		inputPanel.add(label_2);
		inputPanel.add(quantityField);

		JLabel label_3 = new JLabel("Dozu (mg):");
		label_3.setFont(new Font("Bookman Old Style", Font.BOLD, 16));
		inputPanel.add(label_3);
		inputPanel.add(doseField);

		JLabel label_4 = new JLabel("Son Kullanma Tarihi (gg.aa.yyyy):");
		label_4.setFont(new Font("Bookman Old Style", Font.BOLD, 16));
		inputPanel.add(label_4);
		inputPanel.add(expiryField);

		JLabel label_5 = new JLabel("İlaç Adı:");
		label_5.setFont(new Font("Bookman Old Style", Font.BOLD, 16));
		inputPanel.add(label_5);
		inputPanel.add(nameField);

		JLabel label_6 = new JLabel("Firma:");
		label_6.setFont(new Font("Bookman Old Style", Font.BOLD, 16));
		inputPanel.add(label_6);
		inputPanel.add(firmField);

		JLabel label_7 = new JLabel("Birim Fiyatı:");
		label_7.setFont(new Font("Bookman Old Style", Font.BOLD, 16));
		inputPanel.add(label_7);
		inputPanel.add(priceField);

		JButton addButton = new JButton("Listeye Ekle");
		addButton.setBackground(new Color(170, 219, 255));
		addButton.setFont(new Font("Bookman Old Style", Font.BOLD, 16));

		deleteButton = new JButton("Sil");
		deleteButton.setBackground(new Color(170, 219, 255));
		deleteButton.setFont(new Font("Bookman Old Style", Font.BOLD, 16));
		deleteButton.setVisible(false);

		editButton = new JButton("Düzenle");
		editButton.setBackground(new Color(170, 219, 255));
		editButton.setFont(new Font("Bookman Old Style", Font.BOLD, 16));
		editButton.setVisible(false);

		JPanel buttonPanel = new JPanel();
		buttonPanel.setBackground(new Color(208, 255, 234));
		buttonPanel.setLayout(new GridLayout(1, 3, 5, 0));
		buttonPanel.add(addButton);
		buttonPanel.add(editButton);
		buttonPanel.add(deleteButton);

		inputPanel.add(buttonPanel);

		percentageLabel = new JLabel("", SwingConstants.CENTER);
		percentageLabel.setFont(new Font("Bookman Old Style", Font.ITALIC, 20));
		inputPanel.add(percentageLabel);

		String[] columns = { "İlaç Adı", "Miktarı", "Fiyatı", "S.K.T.", "Dozu", "Firma Adı", "Barkodu", };
		medicineTableModel = new DefaultTableModel(columns, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		JTable medicineTable = new JTable(medicineTableModel);
		medicineTable.setBorder(null);
		medicineTable.setSelectionMode(ListSelectionModel.SINGLE_INTERVAL_SELECTION);
		medicineTable.setFillsViewportHeight(true);
		medicineTable.setRowHeight(30);
		JScrollPane tableScrollPane = new JScrollPane(medicineTable);
		tableScrollPane.setViewportBorder(null);
		tableScrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		tableScrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

		TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(medicineTableModel);
		medicineTable.setRowSorter(sorter);

		medicineTable.getTableHeader().setFont(new Font("Bookman Old Style", Font.BOLD, 16));
		medicineTable.setFont(new Font("Bookman Old Style", Font.PLAIN, 16));
		medicineTable.setBackground(new Color(208, 255, 234));
		medicineTable.getTableHeader().setBackground(new Color(220, 235, 254));

		JPanel addOptions = new JPanel();
		addOptions.setBorder(null);
		addOptions.setBackground(new Color(208, 255, 234));
		ilacPanel.add(addOptions, BorderLayout.SOUTH);
		addOptions.setLayout(new BoxLayout(addOptions, BoxLayout.X_AXIS));

		JButton btnNewButton = new JButton("EKLE - DÜZENLE");
		btnNewButton.setToolTipText("izle");
		addOptions.add(btnNewButton);
		btnNewButton.addActionListener(e -> inputPanel.setVisible(!inputPanel.isVisible()));
		btnNewButton.setBackground(new Color(170, 219, 255));
		btnNewButton.setFont(new Font("Bookman Old Style", Font.BOLD, 16));

		ilacPanel.add(inputPanel, BorderLayout.NORTH);
		ilacPanel.add(tableScrollPane, BorderLayout.CENTER);

		addButton.addActionListener(e -> handleAdd());
		deleteButton.addActionListener(e -> handleDelete(medicineTable));
		editButton.addActionListener(e -> handleEdit(medicineTable));

		medicineTable.getSelectionModel().addListSelectionListener(e -> {
			boolean hasSelection = medicineTable.getSelectedRowCount() > 0;
			deleteButton.setVisible(hasSelection);
			editButton.setVisible(hasSelection);
		});

		JPanel nobetciPanel = new JPanel(new BorderLayout());
		nobetciPanel.setBorder(BorderFactory.createTitledBorder("NÖBETÇİ ECZANELER"));
		nobetciPanel.setBackground(new Color(170, 219, 255));

		String[] nobetciColumns = { "Eczane Adı", "Adres" };
		DefaultTableModel nobetciTableModel = new DefaultTableModel(nobetciColumns, 0);
		JTable nobetciTable = new JTable(nobetciTableModel);
		nobetciTable.setFont(new Font("Bookman Old Style", Font.PLAIN, 16));
		nobetciTable.getTableHeader().setFont(new Font("Bookman Old Style", Font.BOLD, 16));
		nobetciTable.setRowHeight(30);
		nobetciTable.setBackground(new Color(208, 255, 234));

		nobetciTableModel.addRow(new Object[] { "Kıymet Eczanesi", "Atatürk Mah. Sağlık Sok. No:1" });
		nobetciTableModel.addRow(new Object[] { "Can Eczanesi", "Cumhuriyet Cad. No:45/A" });
		nobetciTableModel.addRow(new Object[] { "Şifa Eczanesi", "Fatih Mah. Çınar Sok. No:10" });

		JScrollPane nobetciScroll = new JScrollPane(nobetciTable);
		nobetciPanel.add(nobetciScroll, BorderLayout.CENTER);

		tabbedPane.addTab("İlaç Tablosu", ilacPanel);
		tabbedPane.addTab("Nöbetçi Eczaneler", nobetciPanel);

		getContentPane().add(tabbedPane);
		setSize(1000, 600);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		loadData();

		setVisible(true);
		inputPanel.setVisible(false);

	}

	private void updateMedicineTable() {// Tablo güncelleme işlemleri
		medicineTableModel.setRowCount(0);
		for (Medicine medicine : medicineList) {
			medicineTableModel.addRow(new Object[] { medicine.name, medicine.quantity, medicine.unitPrice,
					medicine.expiryDate, medicine.dose, medicine.type, medicine.barcode });
		}
	}

	public static JTextField createValidatedTextField2(String regex, String errorMessage, JTextField nameField, // Barkod
																												// girdi
																												// alanı
																												// işlemleri
			JTextField firmaField, JTextField priceField) {
		JTextField barcodeField = new JTextField();

		barcodeField.addFocusListener(new FocusAdapter() {
			@Override
			public void focusLost(FocusEvent e) {
				String barcode = barcodeField.getText();

				if (!barcode.matches(regex)) {
					JOptionPane.showMessageDialog(null, errorMessage);
					barcodeField.requestFocus();
				} else {

					try {
						BufferedReader reader = new BufferedReader(new FileReader("ilac.txt"));
						String line;
						boolean found = false;

						while ((line = reader.readLine()) != null) {
							String[] parts = line.split(",");
							if (parts[0].equals(barcode)) {

								if (nameField != null || priceField != null || firmaField != null) {

									nameField.setText(parts[1]);
									nameField.disable();
									priceField.setText(parts[2] + "," + parts[3]);
									priceField.disable();
									firmaField.setText(parts[4]);
									firmaField.disable();

									;
								}

								found = true;
								break;
							}
						}

						if (!found) {

							JOptionPane.showMessageDialog(null, "Barkod numarası bulunamadı.");
							nameField.setText(null);
							priceField.setText(null);
							firmaField.setText(null);
							nameField.enable();
							priceField.enable();
							firmaField.enable();
						}
						reader.close();
					} catch (IOException eh) {
						eh.printStackTrace();
						JOptionPane.showMessageDialog(null, "Dosya okuma hatası.");
					}

				}
			}
		});

		return barcodeField;
	}

	private JTextField createValidatedTextField(String regex, String errorMessage, InputValidator validator) {// Genel
																												// girdiler
																												// için
																												// işlemler
		JTextField field = new JTextField();
		field.setInputVerifier(new InputVerifier() {
			@Override
			public boolean verify(JComponent input) {
				String text = field.getText();
				if (!Pattern.matches(regex, text)) {
					JOptionPane.showMessageDialog(EczaneYönetimSistemi.this, errorMessage, "Hata",
							JOptionPane.ERROR_MESSAGE);
					return false;
				}
				if (validator != null) {
					try {
						field.setText(validator.validate(text));
					} catch (IllegalArgumentException ex) {
						JOptionPane.showMessageDialog(EczaneYönetimSistemi.this, ex.getMessage(), "Hata",
								JOptionPane.ERROR_MESSAGE);
						return false;
					}
				}
				return true;
			}
		});
		return field;
	}

	private void handleAdd() {// Ekleme fonksiyonu tanımı

		String name = nameField.getText().trim();
		String quantityText = quantityField.getText().trim();
		String priceText = priceField.getText().trim();
		String expiryDate = expiryField.getText().trim();
		String doseText = doseField.getText().trim();
		String type = firmField.getText().trim();
		String barcode = barcodeField.getText().trim();

		if (name.isEmpty() || quantityText.isEmpty() || priceText.isEmpty() || expiryDate.isEmpty()
				|| doseText.isEmpty() || type.isEmpty() || barcode.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Tüm alanları doldurmanız gerekmektedir.", "Hata",
					JOptionPane.ERROR_MESSAGE);
			return;
		}
		for (int i = 0; i < medicineTableModel.getRowCount(); i++) {
			long tableNumber = Long.parseLong(medicineTableModel.getValueAt(i, 6).toString());

			long sayi = Long.parseLong(barcode.toString());
			if (tableNumber == sayi) {
				JOptionPane.showMessageDialog(this, "Bu ilaç zaten eklenmiş!");
				return;
			}
		}

		int quantity = Integer.parseInt(quantityText);
		String price = priceText;
		double dose = Double.parseDouble(doseText);

		medicineList.add(new Medicine(name, quantity, price, expiryDate, dose, type, barcode));
		SwingWorker<Void, Integer> worker = new SwingWorker<>() {
			@Override
			protected Void doInBackground() throws Exception {
				for (int i = 0; i <= 100; i++) {
					Thread.sleep(5);
					publish(i);
				}
				return null;
			}

			@Override
			protected void process(List<Integer> chunks) {

				int latestValue = chunks.get(chunks.size() - 1);
				percentageLabel.setText(latestValue + "%");
			}

			@Override
			protected void done() {
				percentageLabel.setText("Kayıt Başarılı");

				updateMedicineTable();
				clearFields();
				saveData();
			}

		};

		worker.execute();
	}

	private void handleDelete(JTable table) {// Silme fonksiyonu tanımı
		int selectedRow = table.getSelectedRow();
		if (selectedRow == -1) {
			JOptionPane.showMessageDialog(this, "Silmek için bir satır seçiniz.", "Hata", JOptionPane.ERROR_MESSAGE);
			return;
		}
		if (onayPenceresiGoster("Bu işlemi gerçekleştirmek istediğinizden emin misiniz?", "Onay Penceresi") == 0) {

			medicineTableModel.removeRow(selectedRow);

			saveData();
		}

	}

	private void handleEdit(JTable table) {// Düzenleme Fonksiyonu tanımı
		int selectedRow = table.getSelectedRow();
		if (selectedRow == -1) {
			JOptionPane.showMessageDialog(this, "Düzenlemek için bir satır seçiniz.", "Hata",
					JOptionPane.ERROR_MESSAGE);
			return;
		}

		Medicine selectedMedicine = medicineList.get(selectedRow);
		nameField.setText(selectedMedicine.name);
		quantityField.setText(String.valueOf(selectedMedicine.quantity));
		priceField.setText(String.valueOf(selectedMedicine.unitPrice));
		expiryField.setText(selectedMedicine.expiryDate);
		doseField.setText(String.valueOf(selectedMedicine.dose));
		firmField.setText(selectedMedicine.type);
		barcodeField.setText(selectedMedicine.barcode);
		medicineList.remove(selectedRow);
		medicineTableModel.removeRow(selectedRow);

		nameField.disable();
		priceField.disable();
		firmField.disable();

		saveData();

	}

	private void clearFields() {// Silme fonksiyonu tanımı
		nameField.setText("");
		quantityField.setText("");
		priceField.setText("");
		expiryField.setText("");
		doseField.setText("");
		firmField.setText("");
		barcodeField.setText("");
	}

	private void loadData() {// Kayıtlı verileri getirme
		if (!dataFile.exists()) {
			return;
		}
		try (BufferedReader br = new BufferedReader(new FileReader(dataFile))) {
			String line;
			medicineList.clear();
			while ((line = br.readLine()) != null) {

				String[] parts = line.split(";");
				if (parts.length == 7) {
					String name = parts[0];
					int quantity = Integer.parseInt(parts[1]);
					String price = parts[2];
					String expiryDate = parts[3];
					Double dose = Double.parseDouble(parts[4]);
					String type = parts[5];
					String barcode = parts[6];
					Medicine m = new Medicine(name, quantity, price, expiryDate, dose, type, barcode);
					medicineList.add(m);
				}
			}
			updateMedicineTable();
		} catch (IOException | NumberFormatException e) {
			e.printStackTrace();
			JOptionPane.showMessageDialog(this, "Kayıtlar yüklenirken bir hata oluştu!", "Hata",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	private void saveData() {// Güncel verileri kaydetme
		try (BufferedWriter bw = new BufferedWriter(new FileWriter(dataFile))) {
			for (Medicine m : medicineList) {
				String line = String.join(";", m.name, String.valueOf(m.quantity), String.valueOf(m.unitPrice),
						m.expiryDate, String.valueOf(m.dose), m.type, m.barcode);
				bw.write(line);
				bw.newLine();
			}
		} catch (IOException e) {
			JOptionPane.showMessageDialog(this, "Kayıtlar kaydedilirken bir hata oluştu!", "Hata",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	public static int onayPenceresiGoster(String mesaj, String baslik) {// Silme onay penceresi

		String[] options = { "Evet", "Hayır" };

		int result = JOptionPane.showOptionDialog(null, mesaj, baslik, JOptionPane.DEFAULT_OPTION,
				JOptionPane.QUESTION_MESSAGE, null, options, options[0]);

		return result;
	}

	public static void main(String[] args) {// Swing GUI başlatıcı ve şifre ekranı

		JFrame frame = new JFrame("Admin Girişi");
		JLabel userLabel = new JLabel("Kullanıcı Adı:");
		JLabel passLabel = new JLabel("Şifre:");

		JTextField userTextField = new JTextField(15);
		JPasswordField passwordField = new JPasswordField(15);

		JButton loginButton = new JButton("Giriş Yap");
		JLabel messageLabel = new JLabel("");

		JPanel panel = new JPanel(new GridLayout(4, 1, 10, 10));
		panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

		panel.add(userLabel);
		panel.add(userTextField);
		panel.add(passLabel);
		panel.add(passwordField);
		panel.add(loginButton);
		panel.add(messageLabel);
		passLabel.setFont(new Font("Bookman Old Style", Font.BOLD, 16));
		userLabel.setFont(new Font("Bookman Old Style", Font.BOLD, 16));
		userTextField.setFont(new Font("Bookman Old Style", Font.PLAIN, 16));
		passwordField.setFont(new Font("Bookman Old Style", Font.PLAIN, 16));
		loginButton.setFont(new Font("Bookman Old Style", Font.BOLD, 16));
		loginButton.setBackground(new Color(170, 219, 255));
		panel.setLayout(new GridLayout(3, 5, 15, 3));

		loginButton.addActionListener(new ActionListener() {
			boolean kontrol = true;
			private int failedAttempts = 0;
			SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
			String formattedDate = null;

			@Override
			public void actionPerformed(ActionEvent e) {
				String username = userTextField.getText();
				String password = new String(passwordField.getPassword());

				if (username.equals("admin") && password.equals("1234")) {
					frame.setVisible(false);

					if (!kontrol) {
						JOptionPane.showMessageDialog(null,
								"Başarısız Giriş Denemesi Gerçekleşti! " + "Tarih ve Saat Bilgisi: " + formattedDate,
								"Bilgi", JOptionPane.INFORMATION_MESSAGE);

					}
					frame.dispose();
					SwingUtilities.invokeLater(EczaneYönetimSistemi::new);
				} else {
					failedAttempts++;
					messageLabel.setForeground(new Color(255, 128, 0));
					messageLabel.setText("Bilgiler Hatalı !");
					kontrol = false;
					formattedDate = dateFormat.format(new Date());
					if (failedAttempts >= 3) {
						messageLabel.setText("Çok Sayıda Hatalı Giriş Yapıldı!");
						loginButton.setEnabled(false);
						messageLabel.setForeground(new Color(255, 0, 0));
						new Timer(10000, (e1) -> loginButton.setEnabled(true)).start();
					}
				}
			}
		});

		frame.getContentPane().add(panel);
		frame.setSize(425, 175);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setLocationRelativeTo(null);
		frame.setVisible(true);
		frame.setResizable(false);
		panel.setBackground(new Color(181, 255, 240));

	}

	@FunctionalInterface
	interface InputValidator {// Girdileri kontrol eder
		String validate(String input);
	}
}