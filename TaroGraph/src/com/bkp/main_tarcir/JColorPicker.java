package com.bkp.main_tarcir;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.text.NumberFormat;

import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JPanel;

@SuppressWarnings("serial")
public class JColorPicker extends JPanel {
	
	public static final Dimension DEF_DIM = new Dimension(100, 100);
	public static final int BORDER = 3;
	public static final int MERGE = 20;
	public static final String[] RGB = new String[] {"R:", "G:", "B:"};
	
	public JLabel l_name;
	public JLabel[] labs = new JLabel[3];
	public JFormattedTextField[] ftfs = new JFormattedTextField[3];
	
	public JColorPicker(int x, int y, double size, String name) {
		super();
		setLayout(null);
		
		Dimension trueDim = new Dimension((int) (size * DEF_DIM.width), (int) (size * DEF_DIM.height));
		setBounds(x, y, trueDim.width, trueDim.height);
		int h = trueDim.height / 5;
		
		NumberFormat nf = NumberFormat.getIntegerInstance();
		nf.setMaximumFractionDigits(0);
		
		for(int i = 0; i < 3; i ++) {
			ftfs[i] = new JFormattedTextField(nf);
			ftfs[i].setColumns(3);
			ftfs[i].addKeyListener(new KeyAdapter() {
				@Override
				public void keyPressed(KeyEvent e) {
					if(e.getKeyCode() == 10) {
						checkFtf((JFormattedTextField) e.getComponent(), 255);
						refreshColor();
					}
				}
			});
	        ftfs[i].setBounds(MERGE, (BORDER * 2) + h + (i * (BORDER + h)), trueDim.width / 2, h);
	        super.add(ftfs[i]);
	        
	        labs[i] = new JLabel(RGB[i]);
	        labs[i].setBounds(BORDER, (BORDER * 2) + h + (i * (BORDER + h)), MERGE, h);
	        super.add(labs[i]);
		}
		
		l_name = new JLabel(name);
		l_name.setBounds(BORDER, 0, trueDim.width, h);
		super.add(l_name);
	}
	
	public void refreshColor() {
		try {
			int r = Integer.parseInt(ftfs[0].getValue().toString());
			int g = Integer.parseInt(ftfs[1].getValue().toString());
			int b = Integer.parseInt(ftfs[2].getValue().toString());
			
			setBackground(new Color(r, g, b));
			
			Color contrast = getContrastColor(getBackground());
			for(int i = 0; i < 3; i ++) labs[i].setForeground(contrast);
			l_name.setForeground(contrast);
		} catch(Exception e) {
			e.printStackTrace();
		}
	}
	
	public void applyColor(Color col) {
		if(ftfs[0] != null) ftfs[0].setValue(col.getRed());
		if(ftfs[1] != null) ftfs[1].setValue(col.getGreen());
		if(ftfs[2] != null) ftfs[2].setValue(col.getBlue());
		
		refreshColor();
	}
	
	public static void checkFtf(JFormattedTextField ftf, int max) {
		try {
			int v = Integer.parseInt(ftf.getText().replace(" ",  "").toString());
			// System.out.println(ftf.getText());
			if(v < 0) v = 0;
			if(v > max) v = max;
			
			ftf.setValue(v);
		} catch(Exception e) {
			e.printStackTrace();
		}
	}
	
	public static Color getContrastColor(Color color) {
		  double y = (299 * color.getRed() + 587 * color.getGreen() + 114 * color.getBlue()) / 1000;
		  return y >= 128 ? Color.black : Color.white;
	}
}