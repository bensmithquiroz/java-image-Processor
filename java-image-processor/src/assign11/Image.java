package assign11;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

/**
 * This class represents an image as a two-dimensional array of pixels and
 * provides a number of image filters (via instance methods) for changing the
 * appearance of the image. Application of multiple filters is cumulative; e.g.,
 * obj.redBlueSwapFilter() followed by obj.rotateClockwiseFilter() results in an
 * image altered both in color and orientation.
 *
 * Note: - The pixel in the northwest corner of the image is stored in the first
 * row, first column. - The pixel in the northeast corner of the image is stored
 * in the first row, last column. - The pixel in the southeast corner of the
 * image is stored in the last row, last column. - The pixel in the southwest
 * corner of the image is stored in the last row, first column.
 *
 * @author Prof. Martin and Caleb Clark and Ben Smith
 * @version 04/22/2025
 */
public class Image {

	private Pixel[][] imageArray;

	/**
	 * Creates a new Image object by reading the image file with the given filename.
	 *
	 * DO NOT MODIFY THIS METHOD
	 *
	 * @param filename - name of the given image file to read
	 * @throws IOException if file does not exist or cannot be read
	 */
	public Image(String filename) {
		BufferedImage imageInput = null;
		try {
			imageInput = ImageIO.read(new File(filename));
		} catch (IOException e) {
			System.out.println("Image file " + filename + " does not exist or cannot be read.");
		}

		imageArray = new Pixel[imageInput.getHeight()][imageInput.getWidth()];
		for (int i = 0; i < imageArray.length; i++)
			for (int j = 0; j < imageArray[0].length; j++) {
				int rgb = imageInput.getRGB(j, i);
				imageArray[i][j] = new Pixel((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255);
			}
	}

	/**
	 * Create an Image object directly from a pre-made Pixel array. This is
	 * primarily to be used in testing.
	 *
	 * DO NOT MODIFY THIS METHOD
	 */
	public Image(Pixel[][] imageArray) {
		this.imageArray = imageArray;
	}

	/**
	 * Create a new "default" Image object, whose purpose is to be used in testing.
	 *
	 * The orientation of this image: cyan red green magenta yellow blue
	 *
	 * DO NOT MODIFY THIS METHOD
	 */
	public Image() {
		imageArray = new Pixel[3][2];
		imageArray[0][0] = new Pixel(0, 255, 255); // cyan
		imageArray[0][1] = new Pixel(255, 0, 0); // red
		imageArray[1][0] = new Pixel(0, 255, 0); // green
		imageArray[1][1] = new Pixel(255, 0, 255); // magenta
		imageArray[2][0] = new Pixel(255, 255, 0); // yellow
		imageArray[2][1] = new Pixel(0, 0, 255); // blue
	}

	/**
	 * Gets the pixel at the specified row and column indexes.
	 *
	 * DO NOT MODIFY THIS METHOD
	 *
	 * @param rowIndex    - given row index
	 * @param columnIndex - given column index
	 * @return the pixel at the given row index and column index
	 * @throws IndexOutOfBoundsException if row or column index is out of bounds
	 */
	public Pixel getPixel(int rowIndex, int columnIndex) {
		if (rowIndex < 0 || rowIndex >= imageArray.length)
			throw new IndexOutOfBoundsException("rowIndex must be in range 0-" + (imageArray.length - 1));

		if (columnIndex < 0 || columnIndex >= imageArray[0].length)
			throw new IndexOutOfBoundsException("columnIndex must be in range 0-" + (imageArray[0].length - 1));

		return imageArray[rowIndex][columnIndex];
	}

	public void setPixel(int row, int col, Pixel p) {
		if (row >= 0 && row < imageArray.length && col >= 0 && col < imageArray[0].length)
			imageArray[row][col] = p;
	}

	/**
	 * Writes the image represented by this object to file. Does nothing if the
	 * image length is 0.
	 *
	 * DO NOT MODIFY THIS METHOD
	 *
	 * @param filename - name of image file to write
	 * @throws IOException if file does cannot be written
	 */
	public void writeImage(String filename) {
		if (imageArray.length > 0) {
			BufferedImage imageOutput = new BufferedImage(imageArray[0].length, imageArray.length,
					BufferedImage.TYPE_INT_RGB);

			for (int i = 0; i < imageArray.length; i++)
				for (int j = 0; j < imageArray[0].length; j++)
					imageOutput.setRGB(j, i, imageArray[i][j].getPackedRGB());

			try {
				ImageIO.write(imageOutput, "png", new File(filename));
			} catch (IOException e) {
				System.out.println("The image cannot be written to file " + filename);
			}
		}
	}

	/**
	 * Applies a filter to the image represented by this object such that for each
	 * pixel the red amount and blue amount are swapped.
	 *
	 * HINT: Since the Pixel class does not include setter methods for its private
	 * instance variables, create new Pixel objects with the altered colors.
	 */
	public void redBlueSwapFilter() {
		for (int i = 0; i < imageArray.length; i++) {
			for (int j = 0; j < imageArray[i].length; j++) {
				int oldRed = imageArray[i][j].getRedAmount();
				int oldBlue = imageArray[i][j].getBlueAmount();
				int newRed = oldBlue;
				int newBlue = oldRed;
				Pixel newPixel = new Pixel(newRed, imageArray[i][j].getGreenAmount(), newBlue);
				imageArray[i][j] = newPixel;
			}
		}
	}

	/**
	 * Applies a filter to the image represented by this object such that the color
	 * of each pixel is converted to its corresponding grayscale shade, producing
	 * the effect of a black and white photo. The filter sets the amount of red,
	 * green, and blue all to the value of this average: (originalRed +
	 * originalGreen + originalBlue) / 3
	 *
	 * HINT: Since the Pixel class does not include setter methods for its private
	 * instance variables, create new Pixel objects with the altered colors.
	 */
	public void blackAndWhiteFilter() {
		for (int i = 0; i < imageArray.length; i++) {
			for (int j = 0; j < imageArray[i].length; j++) {
				int oldRed = imageArray[i][j].getRedAmount();
				int oldGreen = imageArray[i][j].getGreenAmount();
				int oldBlue = imageArray[i][j].getBlueAmount();
				int average = (oldRed + oldGreen + oldBlue) / 3;
				Pixel newPixel = new Pixel(average, average, average);
				imageArray[i][j] = newPixel;
			}
		}
	}

	/**
	 * Applies a filter to the image represented by this object such that it is
	 * rotated clockwise (by 90 degrees). This filter rotates directly clockwise, it
	 * should not do this by rotating counterclockwise 3 times.
	 *
	 * HINT: If the image is not square, this filter requires creating a new array
	 * with different lengths. Use the technique of creating and reassigning a new
	 * backing array from BetterDynamicArray (assign06) as a guide for how to make a
	 * second array and eventually reset the imageArray reference to this new array.
	 * Note that we learned how to rotate a square 2D array *left* in Class Meeting
	 * 11.
	 */
	public void rotateClockwiseFilter() {
		int rows = imageArray.length;
		int cols = imageArray[0].length;
		Pixel[][] rotatedArray = new Pixel[cols][rows];
		for (int i = 0; i < rows; i++) {
			for (int j = 0; j < cols; j++) {
				rotatedArray[j][rows - 1 - i] = imageArray[i][j];
			}
		}
		imageArray = rotatedArray;
	}

	/**
	 * Applies a filter to the image by flipping the image horizontally, this is
	 * done by going through each row in the imageArray and swapping values from the
	 * beginning and end until it gets to the middle and they are all flipped, and
	 * it does this to every row.
	 */
	public void flipHorizontalFilter() {
		int rows = imageArray.length;
		int cols = imageArray[0].length;
		for (int i = 0; i < rows; i++) {
			for (int j = 0; j < cols / 2; j++) {
				Pixel temporaryPixel = imageArray[i][j];
				imageArray[i][j] = imageArray[i][cols - 1 - j];
				imageArray[i][cols - 1 - j] = temporaryPixel;
			}
		}
	}

	/**
	 * Applies filter to the image by running through each pixel and setting the
	 * green amount to 0
	 */
	public void noGreenFilter() {
		for (int i = 0; i < imageArray.length; i++) {
			for (int j = 0; j < imageArray[i].length; j++) {
				Pixel noGreenImage = new Pixel(imageArray[i][j].getRedAmount(), imageArray[i][j].getGreenAmount(), 0);
				imageArray[i][j] = noGreenImage;
			}
		}
	}

	/**
	 * This method changes the brightness of an image by using an either positive or
	 * negative integer to make the rgb values either smaller or higher.
	 * 
	 * @param increment The amount more or less it will increment the brightness
	 *                  level
	 */
	public void brightness(int increment) {
		int newRed;
		int newGreen;
		int newBlue;
		for (int i = 0; i < imageArray.length; i++) {
			for (int j = 0; j < imageArray[i].length; j++) {
				// Red amount verifying in bounds and setting variable
				if (imageArray[i][j].getRedAmount() + increment > 255) {
					newRed = 255;
				} else if (imageArray[i][j].getRedAmount() + increment < 0) {
					newRed = 0;
				} else {
					newRed = imageArray[i][j].getRedAmount() + increment;
				}
				// Green amount verifying in bounds and setting variable
				if (imageArray[i][j].getGreenAmount() + increment > 255) {
					newGreen = 255;
				} else if (imageArray[i][j].getGreenAmount() + increment < 0) {
					newGreen = 0;
				} else {
					newGreen = imageArray[i][j].getGreenAmount() + increment;
				}
				// Blue amount verifying in bounds and setting variable
				if (imageArray[i][j].getBlueAmount() + increment > 255) {
					newBlue = 255;
				} else if (imageArray[i][j].getBlueAmount() + increment < 0) {
					newBlue = 0;
				} else {
					newBlue = imageArray[i][j].getBlueAmount() + increment;
				}
				// Applying the change by making new pixel and replacing the spot
				Pixel changedBrightness = new Pixel(newRed, newGreen, newBlue);
				imageArray[i][j] = changedBrightness;
			}
		}
	}

	/**
	 * The crop method takes two coordinates one from the NW corner and one from the
	 * SE corner and crops out everything not within that rectangles bounds.
	 * 
	 * @param NwX x value of NW coordinate
	 * @param NwY y value of NW coordinate
	 * @param SeX x value of SE coordinate
	 * @param SeY y value of SE coordinate
	 */
	public void crop(int NwX, int NwY, int SeX, int SeY) {

		// Check if in bounds
		int height = imageArray.length;
		int width = imageArray[0].length;

		if (NwX < 0 || NwY < 0 || SeX >= width || SeY >= height || NwX > SeX || NwY > SeY) {
			System.out.println("Crop region is out of bounds, try again!");
			return;
		}

		// apply the crop
		int newWidth = SeX - NwX + 1;
		int newHeight = SeY - NwY + 1;
		Pixel[][] template = new Pixel[newHeight][newWidth];

		for (int y = 0; y < newHeight; y++) {
			for (int x = 0; x < newWidth; x++) {
				template[y][x] = imageArray[NwY + y][NwX + x];
			}
		}
		imageArray = template;
	}

	/**
	 * getter for row count.
	 * 
	 * @return - number of rows
	 */
	public int getNumberOfRows() {
		return this.imageArray.length;
	}

	/**
	 * getter for column count.
	 * 
	 * @return - number of columns
	 */
	public int getNumberOfColumns() {
		if (this.imageArray.length == 0)
			return 0;
		return this.imageArray[0].length;
	}

	/**
	 * Makes a copy of the image.
	 * 
	 * @return - the copied array that stores the image.
	 */
	public Image copy() {
		Pixel[][] copiedArray = new Pixel[imageArray.length][imageArray[0].length];
		for (int i = 0; i < imageArray.length; i++) {
			for (int j = 0; j < imageArray[0].length; j++) {
				Pixel original = imageArray[i][j];
				copiedArray[i][j] = new Pixel(original.getRedAmount(), original.getGreenAmount(),
						original.getBlueAmount());
			}
		}
		return new Image(copiedArray);
	}

	// Implementations of the filters used for the filter stamp feature, at specific
	// points.

	/**
	 * Applies the redBlueSwap filter at a specific point.
	 * 
	 * @param row - the row of the array
	 * @param col - the column of the array
	 */
	public void redBlueSwapAt(int row, int col) {
		Pixel pixel = imageArray[row][col];
		int r = pixel.getRedAmount();
		int g = pixel.getGreenAmount();
		int b = pixel.getBlueAmount();
		imageArray[row][col] = new Pixel(b, g, r);

	}

	/**
	 * Applies the blackAndWhite filter at a specific point.
	 * 
	 * @param row - the row of the array
	 * @param col - the column of the array
	 */
	public void blackAndWhiteAt(int row, int col) {
		Pixel pixel = imageArray[row][col];
		int avg = (pixel.getRedAmount() + pixel.getGreenAmount() + pixel.getBlueAmount()) / 3;
		imageArray[row][col] = new Pixel(avg, avg, avg);
	}

	/**
	 * Applies the noGreen filter at a specific point.
	 * 
	 * @param row - the row of the array
	 * @param col - the column of the array
	 */
	public void noGreenAt(int row, int col) {
		Pixel pixel = imageArray[row][col];
		imageArray[row][col] = new Pixel(pixel.getRedAmount(), 0, pixel.getBlueAmount());
	}
}
