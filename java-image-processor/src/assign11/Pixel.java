package assign11;

/**
 * This class handles all pixel objects which are in charge of storing rgb
 * values so they can later be put in a 2d array and allow for displaying
 * images.
 * 
 * @author Ben Smith and Caleb Clark
 * @version 04/22/25
 */
public class Pixel {
	private int red;
	private int green;
	private int blue;

	/**
	 * Constructor that allows you to create new pixel objects with desired rgb
	 * values.
	 * 
	 * @param redAmount   - red rgb value
	 * @param greenAmount - green rgb value
	 * @param blueAmount  - blue rgb value
	 */
	public Pixel(int redAmount, int greenAmount, int blueAmount) {
		if (redAmount > 255 || blueAmount > 255 || greenAmount > 255) {
			throw new IllegalArgumentException("At least one RGB value is out of range");
		}
		this.red = redAmount;
		this.green = greenAmount;
		this.blue = blueAmount;
	}

	/**
	 * Getter for Pixels red amount
	 * 
	 * @return - red rgb value of Pixel
	 */
	public int getRedAmount() {
		return red;
	}

	/**
	 * Getter for Pixels green amount.
	 * 
	 * @return - green rgb value of Pixel
	 */
	public int getGreenAmount() {
		return green;
	}

	/**
	 * Getter for Pixels red amount.
	 * 
	 * @return - red rgb value of Pixel
	 */
	public int getBlueAmount() {
		return blue;
	}

	/**
	 * Gets the packed RGB of a Pixel.
	 * 
	 * @return - Packed RGB value
	 */
	public int getPackedRGB() {
		int packedValue = (red << 16) | (green << 8) | blue;
		return packedValue;
	}
}
