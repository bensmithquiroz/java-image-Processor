package assign11;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.image.BufferedImage;

import javax.swing.JPanel;

/**
 * This class represents a GUI component for displaying an image.
 *
 * @author Prof. Martin, Ben Smith and Caleb Clark
 * @version 04/22/25
 */
public class ImagePanel extends JPanel implements MouseMotionListener, MouseListener {

	private BufferedImage bufferedImg;
	private ImageProcessorFrame IPF;

	// For Custom Filter
	private boolean showPreview = false;
	private String selectedShape = null;
	private int shapeSize = 0;
	private int mouseX = 0;
	private int mouseY = 0;
	private Image imgObj;
	private String selectedFilter;

	/**
	 * Creates a new ImagePanel to display the given image.
	 *
	 * @param img                 - the given image
	 * @param ImageProcessorFrame - The instance of imageProcessorFrame imagePanel
	 *                            is in
	 */
	public ImagePanel(Image img, ImageProcessorFrame IPF) {
		this.IPF = IPF; // Bringing the ImageProcessorFrame instance so we can access variables in it

		int rowCount = img.getNumberOfRows();
		int colCount = img.getNumberOfColumns();

		this.bufferedImg = new BufferedImage(colCount, rowCount, BufferedImage.TYPE_INT_RGB);

		for (int i = 0; i < rowCount; i++)
			for (int j = 0; j < colCount; j++)
				this.bufferedImg.setRGB(j, i, img.getPixel(i, j).getPackedRGB());

		this.setPreferredSize(new Dimension(colCount, rowCount));
		this.addMouseMotionListener(this);
		this.addMouseListener(this);
		this.imgObj = img;
	}

	/**
	 * This method is called by the system when a component needs to be painted.
	 * Which can be at one of three times: --when the component first appears --when
	 * the size of the component changes (including resizing by the user) --when
	 * repaint() is called
	 *
	 * Partially overrides the paintComponent method of JPanel.
	 *
	 * @param g -- graphics context onto which we can draw
	 */
	public void paintComponent(Graphics g) {
		super.paintComponent(g);
		g.drawImage(this.bufferedImg, 0, 0, this);
		Graphics2D g2d = (Graphics2D) g;

		// Cropping rectangle
		if (IPF.isCropping && IPF.cropStartX >= 0 && IPF.cropStartY >= 0) {
			// Determine the coordinates of the crop rectangle
			int NwX = Math.min(IPF.cropStartX, IPF.cropEndX);
			int NwY = Math.min(IPF.cropStartY, IPF.cropEndY);
			int SeX = Math.max(IPF.cropStartX, IPF.cropEndX);
			int Sey = Math.max(IPF.cropStartY, IPF.cropEndY);

			// Set to transparent grey color and draw the rectangle
			g2d.setColor(new Color(105, 105, 105, 125)); // You can choose any color for the crop rectangle
			g2d.setStroke(new BasicStroke(2)); // Optional: make the border thicker
			g2d.fillRect(NwX, NwY, SeX - NwX, Sey - NwY);
		}

		// For Custom Stamp Filter
		if (showPreview && selectedShape != null) {
			g2d.setColor(new Color(105, 105, 105, 125));
			if ("Circle".equals(selectedShape)) {
				g2d.fillOval((mouseX - shapeSize / 2), (mouseY - shapeSize / 2), shapeSize, shapeSize);
			} else if ("Rectangle".equals(selectedShape)) {
				g2d.fillRect((mouseX - shapeSize / 2), (mouseY - shapeSize / 2), shapeSize, shapeSize);
			} else if ("Triangle".equals(selectedShape)) {
				int[] x = new int[3];
				int[] y = new int[3];
				int r = shapeSize / 2;
				double angleOffset = -Math.PI / 2;
				for (int i = 0; i < 3; i++) {
					double angle = angleOffset + i * 2 * Math.PI / 3;
					x[i] = (int) (mouseX + Math.cos(angle) * r);
					y[i] = (int) (mouseY + Math.sin(angle) * r);
				}
				g2d.fillPolygon(x, y, 3);
			} else if ("Star".equals(selectedShape)) {
				int[] x = new int[10];
				int[] y = new int[10];
				double outerRadius = shapeSize / 2;
				double innerRadius = outerRadius * 0.5;
				double startAngle = -Math.PI / 2;
				double angleStep = 2 * Math.PI / 10;
				for (int i = 0; i < 10; i++) {
					double angle = startAngle + i * angleStep;
					double radius;
					if (i % 2 == 0) {
						radius = outerRadius;
					} else {
						radius = innerRadius;
					}
					x[i] = (int) (mouseX + Math.cos(angle) * radius);
					y[i] = (int) (mouseY + Math.sin(angle) * radius);
				}
				g2d.fillPolygon(x, y, 10);
			}
		}
	}

	/**
	 * Sets the show preview boolean value.
	 * 
	 * @param value - the boolean value to be set
	 */
	public void setShowPreview(boolean value) {
		this.showPreview = value;
	}

	/**
	 * Sets the shape of choice to the selected shape.
	 * 
	 * @param shape - the shape selected
	 */
	public void setSelectedShape(String shape) {
		this.selectedShape = shape;
	}

	/**
	 * Sets the size of the shape
	 * 
	 * @param size - size shape is being set to
	 */
	public void setShapeSize(int size) {
		this.shapeSize = size;
	}

	/**
	 * Sets the selected filter
	 * 
	 * @param filterName - the filter selected
	 */
	public void setSelectedFilter(String filterName) {
		this.selectedFilter = filterName;
	}

	/**
	 * Apply's the selected filter at the inputed coordinates.
	 * 
	 * @param row - the row to be changed
	 * @param col - the column to be changed
	 */
	public void applyFilterAt(int row, int col) {
		switch (selectedFilter) {
		case "redBlueSwap":
			imgObj.redBlueSwapAt(row, col);
			break;
		case "blackAndWhite":
			imgObj.blackAndWhiteAt(row, col);
			break;
		case "noGreen":
			imgObj.noGreenAt(row, col);
			break;
		}
		int rgb = imgObj.getPixel(row, col).getPackedRGB();
		bufferedImg.setRGB(col, row, rgb);
	}

	/**
	 * Determines whether a given point (px, py) is inside the shape centered at
	 * (centerX, centerY) with the given size.
	 * 
	 * @param px      - the x coordinate of the point to check
	 * @param py      - the y coordinate of the point to check
	 * @param centerX - the x coordinate of the center of the shape
	 * @param centerY - the y coordinate of the center of the shape
	 * @param size    - the size of the shape
	 * @param shape   - The shape it is checking against
	 * @return - boolean value based on if the point is within a specific shape
	 */
	public boolean isInsideShape(int px, int py, int centerX, int centerY, int size, String shape) {
		int half = size / 2;
		switch (shape) {
		case "Circle":
			// Math for Circle
			// (x - h)^2 + (y - k)^2
			int dx = px - centerX;
			int dy = py - centerY;
			return dx * dx + dy * dy <= half * half;

		case "Rectangle":
			// Math for Rectangle
			// |x - x0| <= sideLength / 2 AND |y-y0| <= sideLength / 2
			return Math.abs(px - centerX) <= half && Math.abs(py - centerY) <= half;
		case "Triangle":
			// Math for Triangle
			// 3 points on a circle 120 degrees apart (-90 degrees + sides * 120 degrees)
			// Angle steps of 120 degrees
			int[] x = new int[3];
			int[] y = new int[3];
			int r = size / 2;
			double angleOffset = -Math.PI / 2;
			for (int i = 0; i < 3; i++) {
				double angle = angleOffset + i * 2 * Math.PI / 3;
				x[i] = (int) (centerX + Math.cos(angle) * r);
				y[i] = (int) (centerY + Math.sin(angle) * r);
			}
			return pointInPolygon(px, py, x, y, 3);
		case "Star":
			// Math for star
			// 10 alternating points (inner & outer)
			// same as triangle, for 10 points
			int[] sx = new int[10];
			int[] sy = new int[10];
			double outerR = size / 2;
			double innerR = outerR * 0.5;
			double step = 2 * Math.PI / 10;
			double startAngle = -Math.PI / 2;

			for (int i = 0; i < 10; i++) {
				double angle = startAngle + i * step;
				double radius;
				if (i % 2 == 0) {
					radius = outerR;
				} else {
					radius = innerR;
				}
				sx[i] = (int) (centerX + Math.cos(angle) * radius);
				sy[i] = (int) (centerY + Math.sin(angle) * radius);
			}
			return pointInPolygon(px, py, sx, sy, 10);
		}
		return false;

	}

	/**
	 * Determines whether a point is inside a polygon defined by arrays (x,y) Uses
	 * Ray-Casting to determine if point is inside or not
	 * 
	 * @param px x coordinate of point to test
	 * @param py y coordinate of point to test
	 * @param x  array of x coordinates of polygons points
	 * @param y  array of y coordinates of polygons points
	 * @param n  number of points in the polygon
	 * @return true if the point is inside, false if point is not inside polygon
	 */
	public boolean pointInPolygon(int px, int py, int[] x, int[] y, int n) {
		boolean inside = false;
		for (int i = 0, j = n - 1; i < n; j = i++) {
			if ((y[i] > py) != (y[j] > py) && px < (x[j] - x[i]) * (py - y[i]) / (y[j] - y[i]) + x[i]) {
				inside = !inside;
			}
		}
		return inside;
	}

	// Required by a serializable class
	private static final long serialVersionUID = 1L;

	/**
	 * Method implemented by MouseMotionListener that continuously updates the x and
	 * y values of the mouse cursor for the rectangle.
	 * 
	 */
	@Override
	public void mouseDragged(MouseEvent e) {
		IPF.cropEndX = e.getX();
		IPF.cropEndY = e.getY();
		repaint();
	}

	/**
	 * Method implemented by MouseMotionListener that gets the mouses x and y
	 * coordinates.
	 * 
	 */
	@Override
	public void mouseMoved(MouseEvent e) {
		// getting the mouse position
		mouseX = e.getX();
		mouseY = e.getY();
		repaint();
	}

	/**
	 * Method implemented from MouseListener that keeps track of the point clicked,
	 * which is used for the custom filter applying.
	 * 
	 */
	@Override
	public void mouseClicked(MouseEvent e) {
		if (!showPreview || selectedShape == null || selectedFilter == null)
			return;
		ImageProcessorFrame parent = (ImageProcessorFrame) this.getTopLevelAncestor();
		parent.pushUndo();

		int clickX = e.getX();
		int clickY = e.getY();

		int rows = imgObj.getNumberOfRows();
		int cols = imgObj.getNumberOfColumns();
		for (int i = 0; i < rows; i++) {
			for (int j = 0; j < cols; j++) {
				if (isInsideShape(j, i, clickX, clickY, shapeSize, selectedShape)) {
					applyFilterAt(i, j);
				}
			}
		}
		revalidate();
		repaint();
	}

	/**
	 * This method implemented by MouseListener keeps track of the coordinate when
	 * mouse is pressed for the start of the rectangle for cropping.
	 * 
	 */
	@Override
	public void mousePressed(MouseEvent e) {
		// Getting the coordinates of the start of the rectangle for cropping
		IPF.cropStartX = e.getX();
		IPF.cropStartY = e.getY();
		repaint();
	}

	/**
	 * This method implemented by MouseListener tracks when the mouse is released,
	 * finishing the rectangle and sending off the info gathered to crop the image.
	 * 
	 */
	@Override
	public void mouseReleased(MouseEvent e) {
		// Gets the final coordinates to complete the rectangle of the cropped region
		IPF.cropEndX = e.getX();
		IPF.cropEndY = e.getY();
		repaint();

		// Sets the values for the coordinates of the rectangle that is being cropped,
		// and then apply's the crop
		if (IPF.isCropping) {
			int x1 = Math.min(IPF.cropStartX, IPF.cropEndX);
			int y1 = Math.min(IPF.cropStartY, IPF.cropEndY);
			int x2 = Math.max(IPF.cropStartX, IPF.cropEndX);
			int y2 = Math.max(IPF.cropStartY, IPF.cropEndY);

			IPF.applyCrop(x1, y1, x2, y2);
			IPF.isCropping = false;
			repaint();
		}
	}

	// Unused MouseListener implementations

	@Override
	public void mouseEntered(MouseEvent e) {
	}

	@Override
	public void mouseExited(MouseEvent e) {
	}
}
