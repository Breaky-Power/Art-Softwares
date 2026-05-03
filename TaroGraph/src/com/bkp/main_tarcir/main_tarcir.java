package com.bkp.main_tarcir;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.text.NumberFormat;
import java.util.ArrayList;

import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JFormattedTextField;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

public class main_tarcir {
	
	public static final int NUM_RAW = 4;
	public static final int NUM_COL = 4;
	public static final int BORDER = 3;
	
	public static final Color INIT_c_bg = Color.WHITE;
	public static final Color INIT_c_ray = Color.GRAY;
	public static final Color INIT_c_dot = Color.DARK_GRAY;
	
	public static String TMP_PATH = "C:\\";
	
	public static JFrame f;
	public static JPanel p;
	public static JPanel preview;
	public static Thread t;
	
	public static JColorPicker cp_bg;
	public static JColorPicker cp_ray;
	public static JColorPicker cp_dot;
	
	public static JFormattedTextField[] fields = new JFormattedTextField[30];
	public static JLabel[] labels = new JLabel[30];
	
	public static JButton b_save;
	public static JSlider sl_ray;
	public static JSlider sl_dot;
	public static JLabel l_sl_icons;
	
	public static JTextField tf_res;
	public static JLabel l_ftf_res;
	
	public static int brd = 20;
	
	public static float ray_size = 1.5f;
	public static int dot_size = 2;
	
	@SuppressWarnings("serial")
	public static void main(String[] args) {
		try {
			TMP_PATH = System.getProperty("user.dir") + "\\== TARO_GRAPH_SAVES ==\\";
			
			File folder = new File(TMP_PATH);
			if(!folder.exists()) {
				folder.mkdir();
				
				System.out.println("Directory sucessully created !!");
			}
		} catch(Exception e) {
			e.printStackTrace();
		}
		
		f = new JFrame("Taro Graph");
		f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		f.setBounds(50, 50, 393, 615);
		f.setResizable(false);
		f.setLayout(null);
		
		p = new JPanel();
		p.setLayout(null);
		p.setBackground(new Color(180, 110, 240));
		f.setContentPane(p);
		
		preview = new JPanel() {
			public void paint(Graphics gRaw) {
				Graphics2D g = (Graphics2D) gRaw;
				
				BufferedImage circle = genCircle(preview.getWidth(), brd, cp_bg.getBackground(), cp_ray.getBackground(), cp_dot.getBackground(), ray_size, dot_size, getDatas(), false);
				
				g.drawImage(circle, 0, 0, null);
				g.setStroke(new BasicStroke(2.3f * BORDER));
				g.setColor(new Color(120, 20, 150));
				g.drawRect(BORDER, BORDER, preview.getWidth() - (2 * BORDER), preview.getHeight() - (2 * BORDER));
				g.setStroke(new BasicStroke(1f));
			}
		};
		preview.setBounds(20, 20, 260, 260);
		preview.setBackground(Color.WHITE);
		p.add(preview);
		
		cp_bg = new JColorPicker(20, 300, 1d, "Background");
		cp_bg.applyColor(INIT_c_bg);
		p.add(cp_bg);
		
		cp_ray = new JColorPicker(140, 300, 1d, "Rays");
		cp_ray.applyColor(INIT_c_ray);
		p.add(cp_ray);
		
		cp_dot = new JColorPicker(260, 300, 1d, "Dots");
		cp_dot.applyColor(INIT_c_dot);
		p.add(cp_dot);
		
		NumberFormat nf = NumberFormat.getIntegerInstance();
		for(int i = 0; i < fields.length; i ++) {
			fields[i] = new JFormattedTextField(nf);
			fields[i].setColumns(3);
			fields[i].addKeyListener(new KeyAdapter() {
				@Override
				public void keyPressed(KeyEvent e) {
					if(e.getKeyCode() == 10) {
						JColorPicker.checkFtf((JFormattedTextField) e.getComponent(), 100);
					}
				}
			});
			
			fields[i].setBounds(40 + (70 * (i % 5)), 420 + (25 * (i / 5)), 40, 20);
			p.add(fields[i]);
			
			labels[i] = new JLabel((i + 1) + ":");
			labels[i].setBounds(20 + (70 * (i % 5)), 420 + (25 * (i / 5)), 60, 20);
			p.add(labels[i]);
		}
		
		b_save = new JButton("SAVE");
		b_save.setBounds(295, 20, 70, 35);
		b_save.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				try {
					String s_size = tf_res.getText();
					s_size.replace(" ", "");
					System.out.println("<" + s_size + ">");
					saveImg(genCircle(Integer.parseInt(s_size), brd, cp_bg.getBackground(), cp_ray.getBackground(), cp_dot.getBackground(), ray_size, dot_size, getDatas(), true), TMP_PATH, System.nanoTime());
				} catch(Exception ex) {
					ex.printStackTrace();
				}
			}
		});
		p.add(b_save);
		
		sl_ray = new JSlider(1, 1, 100, 30);
		sl_ray.setBounds(300, 150, 20, 100);
		sl_ray.addChangeListener(new ChangeListener() {
			@Override
			public void stateChanged(ChangeEvent e) {
				System.out.println(sl_ray.getValue());
				ray_size = sl_ray.getValue() * 0.05f;
			}
		});
		p.add(sl_ray);
		
		sl_dot = new JSlider(1, 1, 100, 30);
		sl_dot.setBounds(336, 150, 20, 100);
		sl_dot.addChangeListener(new ChangeListener() {
			@Override
			public void stateChanged(ChangeEvent e) {
				System.out.println(sl_dot.getValue());
				dot_size = sl_dot.getValue() / 10;
			}
		});
		p.add(sl_dot);
		
		l_sl_icons = new JLabel("/     \u2022");
		l_sl_icons.setFont(new Font("Arial", 1, 22));
		l_sl_icons.setBounds(306, 250, 100, 30);
		p.add(l_sl_icons);
		
		tf_res = new JTextField();
		tf_res.setText("1000");
		tf_res.setBounds(300, 88, 55, 20);
		tf_res.setColumns(4);
		tf_res.addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				if(e.getKeyCode() == 10) {
					// JColorPicker.checkFtf((JFormattedTextField) e.getComponent(), 9999);
					try {
						Integer.parseInt(tf_res.getText());
					} catch(Exception ex) {
						System.err.println("Err: wrong size integer parse format !");
						tf_res.setText("100");
					}
				}
			}
		});
		p.add(tf_res);
		
		l_ftf_res = new JLabel("Res : ");
		l_ftf_res.setFont(new Font("Arial", 1, 14));
		l_ftf_res.setBounds(300, 62, 100, 30);
		p.add(l_ftf_res);
		
		t = new Thread() {
			public void run() {
				while(true) {
					try {
						sleep(10L);
					} catch (InterruptedException e) {
						e.printStackTrace();
					}
					
					p.repaint();
				}
			}
		};
		t.start();
		
		f.setVisible(true);
	}
	
	public static Integer[] getDatas() {
		ArrayList<Integer> ret = new ArrayList<>();
		
		for(int i = 0; i < fields.length; i ++) {
			try {
				ret.add(Integer.parseInt(fields[i].getText()));
			} catch(Exception e) {
				// DO NOTHING //
			}
		}
		
		return ret.toArray(new Integer[ret.size()]);
	}
	
	public static BufferedImage genCircle(int size, int brd, Color c_bg, Color c_ray, Color c_dot, float ray_size, int dot_size, Integer[] data, boolean antialias) {
		BufferedImage ret = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = ret.createGraphics();
		
		int t_brd = size * brd / 200;
		float t_ray_size = size * ray_size / 200f;
		int t_dot_size= size * dot_size / 200;
		
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, antialias ? RenderingHints.VALUE_ANTIALIAS_ON : RenderingHints.VALUE_ANTIALIAS_OFF);
		
		g.setColor(c_bg);
		g.fillRect(0, 0, size, size);
		
		g.setColor(c_ray);
		g.setStroke(new BasicStroke(t_ray_size));
		for(int i = 0; i < data.length; i ++) {
			int move = i * ((size - (2 * t_brd)) / 2) / data.length;
			g.drawOval(t_brd + move, t_brd + move, size - (2 * (t_brd + move)), size - (2 * (t_brd + move)));
		}
		
		g.setColor(c_dot);
		for(int i = 0; i < data.length; i ++) {
			double move = i * ((size - (2 * t_brd)) / 2) / data.length;
			for(int j = 0; j < data[i]; j ++) {
				double x = ((double) size / 2) + ((((size * 0.5d) - (double) t_brd - move) * Math.cos((-Math.PI / 2d) + (2d * Math.PI * ((double) j / (double) data[i])))));
				double y = ((double) size / 2) + ((((size * 0.5d) - (double) t_brd - move) * Math.sin((-Math.PI / 2d) + (2d * Math.PI * ((double) j / (double) data[i])))));
				
				g.fillOval((int) x - t_dot_size, (int) y - t_dot_size, (2 * t_dot_size) + 1, (2 * t_dot_size) + 1);
			}
		}
		
		g.dispose();
		
		return ret;
	}
	
	public static void saveImg(BufferedImage img, String path, long l) {
		try {
		    File outputfile = new File(path + l + ".png");
		    ImageIO.write(img, "png", outputfile);
		    
		    System.out.println("image saves at : " + outputfile.getAbsolutePath());
		} catch (Exception e) {
			System.err.println("error saving image");
		}
	}
}