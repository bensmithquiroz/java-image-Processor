package assign11;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * This class handles the frame in which all the image processing happens, it
 * sets up the frame and sets all the default values for it. It also handles all
 * the menus and buttons within the frame and initiates functionality when the
 * menus and buttons are clicked. It also stores the image being processed with
 * help from Image and ImagePanel class.
 * 
 * @author Ben Smith & Caleb Clark
 * @version 04/22/25
 */
public class ImageProcessorFrame extends JFrame implements ActionListener, ChangeListener, MouseMotionListener {

	// Menus
	private JMenu filterMenu;
	private JMenu fileMenu;
	private JButton undo;

	// Menu items
	private JMenuItem newImageFile;
	private JMenuItem saveImageFile;
	private JMenuItem redBlueSwap;
	private JMenuItem blackAndWhite;
	private JMenuItem rotateClockwise;
	private JMenuItem flipHorizontal;
	private JMenuItem noGreen;
	private JMenuItem brightness;
	private JMenuItem crop;
	private JMenuItem filterStamp;

	private Image dispImage;

	// Sliders
	private JPanel sliders;
	private JSlider bSlider;
	private JSlider shapeSlider;

	// Panels
	private JPanel mainPanel;
	private ImagePanel imagePanel;
	private JPanel stampPanel;

	// Undo Memory
	private ArrayList<Image> undoMemory;

	// Cropping Variables
	public boolean isCropping = false;
	public int cropStartX, cropStartY;
	public int cropEndX, cropEndY;

	// Combo Boxes
	private JComboBox<String> shapesMenu;
	private JComboBox<String> stampFilterMenu;

	// Custom Filter Selection
	private String selectedShape;
	private String selectedFilter;
	private boolean isStampMode;

	/**
	 * TO-DO Step 6: Rectangle for cropping Step 8: Enable/Disable image filters
	 * when rectangle is being drawn Step 9: Undo Button Step 9a: Extract repeated
	 * code to helper methods? Step 10: Custom Filter Step 11: Video
	 */

	/**
	 * Creates the frame for the image processor Creates a menu bar with file and
	 * filter options Creates menu options for opening and saving files Creates menu
	 * options for applying filters
	 */
	public ImageProcessorFrame() {
		undoMemory = new ArrayList<Image>();
		mainPanel = new JPanel(new BorderLayout());

		// File Menu
		JMenuBar menubar = new JMenuBar();
		fileMenu = new JMenu("File");
		this.newImageFile = new JMenuItem("Open new image");
		this.saveImageFile = new JMenuItem("Save filtered image");

		this.newImageFile.addActionListener(this);
		this.saveImageFile.addActionListener(this);

		fileMenu.add(this.newImageFile);
		fileMenu.add(this.saveImageFile);
		this.saveImageFile.setEnabled(false);
		menubar.add(fileMenu);

		// Filter Menu
		filterMenu = new JMenu("Filters");
		this.redBlueSwap = new JMenuItem("Red-Blue Swap");
		this.redBlueSwap.setToolTipText("Swaps Red and Blue in RGB model for color");
		this.blackAndWhite = new JMenuItem("Black and White");
		this.blackAndWhite.setToolTipText("Image becomes black and white");
		this.rotateClockwise = new JMenuItem("Rotate Clockwise");
		this.rotateClockwise.setToolTipText("Rotates image clockwise");
		this.flipHorizontal = new JMenuItem("Flip Horizontally");
		this.flipHorizontal.setToolTipText("Flips Image Horizontally");
		this.noGreen = new JMenuItem("No Green");
		this.noGreen.setToolTipText("Removes green value in RGB model for color");
		this.brightness = new JMenuItem("Brightness");
		this.brightness.setToolTipText("Allows you to modify the images brightness");
		this.crop = new JMenuItem("Crop");
		this.crop.setToolTipText(
				"Click and drag through the image to make a rectangle of the part you want to keep, all else will be cropped out. *It will not crop if the selected region gos out of the pictures frame*");
		this.filterStamp = new JMenuItem("Filter Stamp");
		this.filterStamp.setToolTipText("Select Shape and filter to stamp on image");
		filterMenu.add(this.redBlueSwap);
		filterMenu.add(this.blackAndWhite);
		filterMenu.add(this.rotateClockwise);
		filterMenu.add(this.flipHorizontal);
		filterMenu.add(this.noGreen);
		filterMenu.add(this.brightness);
		filterMenu.add(this.crop);
		filterMenu.add(this.filterStamp);
		menubar.add(filterMenu);

		this.redBlueSwap.addActionListener(this);
		this.blackAndWhite.addActionListener(this);
		this.rotateClockwise.addActionListener(this);
		this.flipHorizontal.addActionListener(this);
		this.noGreen.addActionListener(this);
		this.brightness.addActionListener(this);
		this.crop.addActionListener(this);
		this.filterStamp.addActionListener(this);

		// Undo Button
		undo = new JButton("Undo");
		menubar.add(undo);

		this.undo.setToolTipText("Undo a filter");
		this.undo.addActionListener(this);
		undo.setEnabled(true);

		this.setJMenuBar(menubar);

		bSlider = new JSlider(-200, 200, 0); // Adds Slider
		shapeSlider = new JSlider(10, 200, 50);

		bSlider.setMinorTickSpacing(10); // Sets small ticks between big numbers
		bSlider.setMajorTickSpacing(50); // Sets ticks for big numbers
		bSlider.setPaintTicks(true); // Paints the ticks
		bSlider.setPaintLabels(true); // Labels big numbers
		bSlider.addChangeListener(this); // enables change listener to listen for changes

		shapeSlider.setMinorTickSpacing(10); // Sets small ticks between big numbers
		shapeSlider.setMajorTickSpacing(30); // Sets ticks for big numbers
		shapeSlider.setPaintTicks(true); // Paints the ticks
		shapeSlider.setPaintLabels(true); // Labels big numbers
		shapeSlider.addChangeListener(this); // enables change listener to listen for changes

		JLabel brightnessLabel = new JLabel("Set Brightness, release mouse to confirm"); // Sets label for slider

		// Creates Brightness slider + label
		sliders = new JPanel();
		sliders.setLayout(new GridLayout(2, 2));
		sliders.add(brightnessLabel);
		sliders.add(bSlider);

		// Shapes Menu
		String[] shapes = { "Rectangle", "Triangle", "Circle", "Star" };
		shapesMenu = new JComboBox<String>(shapes);
		shapesMenu.addActionListener(this);

		// Stamp Filters Menu
		String[] filters = { "redBlueSwap", "blackAndWhite", "noGreen" };
		stampFilterMenu = new JComboBox<String>(filters);
		stampFilterMenu.addActionListener(this);

		// Stamp Panel
		stampPanel = new JPanel();
		stampPanel.add(shapesMenu);
		stampPanel.add(stampFilterMenu);
		stampPanel.add(shapeSlider);

		// Sets blank image as default, adds to main panel
		imagePanel = new ImagePanel(new Image(), this);
		mainPanel.add(imagePanel, BorderLayout.CENTER);
		filterMenu.setEnabled(false);
		undo.setEnabled(false);

		this.setDefaultCloseOperation(EXIT_ON_CLOSE);
		setTitle("Image Processor");
		this.setContentPane(mainPanel);
		setPreferredSize(new Dimension(1000, 800));
		pack();
	}

	private static final long serialVersionUID = 1L;

	// Getter Methods for Crop

	/**
	 * Gets the boolean value determining if isCropping is enabled
	 *
	 * @return boolean valuje of isCropping
	 */
	public boolean getIsCropping() {
		return this.isCropping;
	}

	/**
	 * Gets the value of crop start x
	 * 
	 * @return int value of cropStartX coordinate
	 */
	public int getCropStartX() {
		return this.cropStartX;
	}

	/**
	 * Gets the cropStartY value
	 *
	 * @return int value of cropStartY
	 */
	public int getCropStartY() {
		return this.cropStartY;
	}

	/**
	 * Gets crop ending coordinates, in this case x value
	 *
	 * @return int of x coordinate of crop end
	 */
	public int getCropEndX() {
		return this.cropEndX;
	}

	/**
	 * Gets the crop ending coordinate of the y value
	 *
	 * @return int of y coordinate of crop end
	 */
	public int getCropEndY() {
		return this.cropEndY;
	}

	/**
	 * Performs actions when objects are clicked Enables user to open and save files
	 * Once file is selected, user can apply filters User can only save files after
	 * applying a filter
	 */
	public void actionPerformed(ActionEvent e) {
		Object src = e.getSource();
		if (src == newImageFile) {
			JFileChooser chooser = new JFileChooser();
			FileNameExtensionFilter loadFilter = new FileNameExtensionFilter(".jpg, .jpeg, .png, .bmp, .gif ", "jpg",
					"jpeg", "png", "bmp", "gif");
			chooser.setFileFilter(loadFilter);
			int returnVal = chooser.showOpenDialog(getParent());
			if (returnVal == JFileChooser.APPROVE_OPTION) {
				dispImage = new Image(chooser.getSelectedFile().getAbsolutePath());
				undoMemory.clear();
				undoMemory.add(dispImage.copy());
				revalidate();

				filterMenu.setEnabled(true);
				mainPanel.remove(sliders);
				mainPanel.remove(imagePanel);
				imagePanel = new ImagePanel(dispImage, this);
				mainPanel.add(imagePanel);
				setContentPane(mainPanel);
			} else {
				JOptionPane.showMessageDialog(null, "NO IMAGE SELECTED", "Error", JOptionPane.WARNING_MESSAGE);
			}
		} else if (src == saveImageFile) {
			JFileChooser saver = new JFileChooser();
			saver.setSelectedFile(new File("AlteredFox.jpg"));
			saver.setFileFilter(new FileNameExtensionFilter(null, ".jpg"));
			saver.setDialogTitle("Select Location for new file");
			if (saver.showSaveDialog(null) != JFileChooser.APPROVE_OPTION) {
				JOptionPane.showMessageDialog(null, "Save file cancelled.");
				return;
			}
			int rows = dispImage.getNumberOfRows();
			int cols = dispImage.getNumberOfColumns();

			BufferedImage img = new BufferedImage(cols, rows, BufferedImage.TYPE_INT_RGB);

			for (int i = 0; i < rows; i++) {
				for (int j = 0; j < cols; j++) {
					img.setRGB(j, i, dispImage.getPixel(i, j).getPackedRGB());
				}
			}
			try {
				ImageIO.write(img, "jpg", saver.getSelectedFile());
				JOptionPane.showMessageDialog(null, "The image was saved successfully");
			} catch (IOException ex) {
				JOptionPane.showMessageDialog(null, "The image cannot be written to file.");
			}

		} else {
			if (src == redBlueSwap) {
				applyRedBlueSwap();
			} else if (src == blackAndWhite) {
				applyBlackAndWhite();
			} else if (src == rotateClockwise) {
				applyRotateClockwise();
			} else if (src == flipHorizontal) {
				applyFlipHorizontal();
			} else if (src == noGreen) {
				applyNoGreen();
			} else if (src == brightness) {
				applyBrightness();
			} else if (src == crop) {
				startCrop();
			} else if (src == undo) {
				if (undoMemory.size() > 1) {
					dispImage = undoMemory.get(undoMemory.size() - 1);
					undoMemory.remove(undoMemory.size() - 1);
					mainPanel.remove(imagePanel);
					imagePanel = new ImagePanel(dispImage, this);
					mainPanel.add(imagePanel);
					if (isStampMode) {
						imagePanel.setShowPreview(true);
						imagePanel.setSelectedShape(selectedShape);
						imagePanel.setShapeSize(shapeSlider.getValue());
						imagePanel.setSelectedFilter(selectedFilter);
					}
					setContentPane(mainPanel);
					revalidate();
					repaint();

					if (undoMemory.size() <= 1) {
						undo.setEnabled(false);
					}
				}
			} else if (src == filterStamp) {
				isStampMode = true;
				this.add(stampPanel, BorderLayout.SOUTH);
				selectedShape = (String) shapesMenu.getSelectedItem();
				selectedFilter = (String) stampFilterMenu.getSelectedItem();
				imagePanel.setSelectedShape(selectedShape);
				imagePanel.setShapeSize(shapeSlider.getValue());
				imagePanel.setShowPreview(true);
				imagePanel.setSelectedFilter(selectedFilter);
				revalidate();
				repaint();
			} else if (src == shapesMenu) {
				selectedShape = (String) shapesMenu.getSelectedItem().toString();
				imagePanel.setSelectedShape(selectedShape);
				imagePanel.setShowPreview(true);
				imagePanel.setShapeSize(shapeSlider.getValue());
			} else if (src == stampFilterMenu) {
				selectedFilter = (String) stampFilterMenu.getSelectedItem();
				imagePanel.setSelectedFilter(selectedFilter);
			}
		}
	}

	// Default method with changeListener
	@Override
	public void stateChanged(ChangeEvent e) {
		JSlider src = (JSlider) e.getSource();
		// If the slider isn't currently adjusting AND the source is the brightness
		// Slider
		if (!src.getValueIsAdjusting() && src == this.bSlider) {
			// get value from the slider
			int val = (int) src.getValue();
			// remove imagePanel (to remove default)
			mainPanel.remove(imagePanel);
			// adjusts dispImage brightness
			pushUndo();
			dispImage.brightness(val);
			undo.setEnabled(true);
			// creates new imagePanel with dispImage
			imagePanel = new ImagePanel(dispImage, this);
			// adds imagePanel to mainPanel
			mainPanel.add(imagePanel);
			// Removes sliders after mouse lets go
			mainPanel.remove(sliders);
			revalidate();
			repaint();
		}
		if (!src.getValueIsAdjusting() && src == this.shapeSlider) {
			int val = (int) src.getValue();
			imagePanel.setShapeSize(val);
		}
	}

	/**
	 * This method applys the RedBlueSwap to the dispImage, while also keeping track
	 * of undo and setting up the new imagePanel
	 */
	public void applyRedBlueSwap() {
		pushUndo();
		dispImage.redBlueSwapFilter();
		prepareFilterUI();
		imagePanel.setShowPreview(false);

	}

	/**
	 * This method applys the BlackAndWhite to the dispImage, while also keeping
	 * track of undo and setting up the new imagePanel
	 */
	public void applyBlackAndWhite() {
		pushUndo();
		dispImage.blackAndWhiteFilter();
		prepareFilterUI();
		imagePanel.setShowPreview(false);

	}

	/**
	 * This method applys the RotateClockwise to the dispImage, while also keeping
	 * track of undo and setting up the new imagePanel
	 */
	public void applyRotateClockwise() {
		pushUndo();
		dispImage.rotateClockwiseFilter();
		prepareFilterUI();
		imagePanel.setShowPreview(false);

	}

	/**
	 * This method applys the FlipHorizontal to the dispImage, while also keeping
	 * track of undo and setting up the new imagePanel
	 */
	public void applyFlipHorizontal() {
		pushUndo();
		dispImage.flipHorizontalFilter();
		prepareFilterUI();
		imagePanel.setShowPreview(false);
	}

	/**
	 * This method applys the noGreen to the dispImage, while also keeping track of
	 * undo and setting up the new imagePanel
	 */
	public void applyNoGreen() {
		pushUndo();
		dispImage.noGreenFilter();
		prepareFilterUI();
		imagePanel.setShowPreview(false);

	}

	/**
	 * This method sets up the brightness bar to the dispImage, while also keeping
	 * track of undo and setting up the new imagePanel
	 */
	public void applyBrightness() {
		prepareSliderUI();
		imagePanel.setShowPreview(false);

	}

	/**
	 * Initiates the start of cropping and tells imagePanel isCropping is on
	 */
	public void startCrop() {
		isCropping = true;
		cropStartX = cropStartY = cropEndX = cropEndY = -1;
		imagePanel.setShowPreview(true);
		imagePanel.repaint();
	}

	/**
	 * This method gets called from ImagePanel after the rectangle is drawn by the
	 * user, and uses the coordinates received to crop.
	 *
	 * @param - NwX North west x coordinate
	 * @param - NwY North west y coordinate
	 * @param - SeX South east x coordinate
	 * @param - SeY SOuth east y coordinate
	 */
	public void applyCrop(int NwX, int NwY, int SeX, int SeY) {
		pushUndo();
		dispImage.crop(NwX, NwY, SeX, SeY);
		prepareFilterUI();
		imagePanel.setShowPreview(false);
	}

	/**
	 * This method updates the imagePanel by removing the old one and making a new
	 * one and setting all the default values and preparing it to display an image
	 */
	public void updateImagePanel() {
		mainPanel.remove(imagePanel);
		imagePanel = new ImagePanel(dispImage, this);
		if (isStampMode) {
			imagePanel.setShowPreview(true);
			imagePanel.setSelectedShape(selectedShape);
			imagePanel.setShapeSize(shapeSlider.getValue());
		} else {
			imagePanel.setShowPreview(false);

		}
		mainPanel.add(imagePanel);
		setContentPane(mainPanel);
		revalidate();
		repaint();
	}

	/**
	 * Prepares the filter UI by setting to defaults and updating it
	 * 
	 */
	public void prepareFilterUI() {
		isStampMode = false;
		saveImageFile.setEnabled(true);
		mainPanel.remove(sliders);
		mainPanel.remove(stampPanel);
		updateImagePanel();
	}

	/**
	 * Prepares the slider by setting defaults, location and refreshing
	 * 
	 */
	public void prepareSliderUI() {
		bSlider.setValue(0);
		updateImagePanel();
		mainPanel.add(sliders, BorderLayout.SOUTH);
		mainPanel.remove(stampPanel);
		revalidate();
		repaint();
	}

	/**
	 * Helper method to add image to undo array
	 */
	public void pushUndo() {
		undoMemory.add(dispImage.copy());
		undo.setEnabled(true);
	}

	/**
	 * Unused method from mouseMotionListener
	 */
	@Override
	public void mouseDragged(MouseEvent e) {
	}

	/**
	 * Repaints when mouse cursor is moved
	 */
	@Override
	public void mouseMoved(MouseEvent e) {
		repaint();
	}
}
