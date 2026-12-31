package name.ncg777.maths;

/**
 * Indexes binary rhythms by a Walsh row, its polarity, and corrections.
 * A set bit in the rhythm represents a negative Hadamard entry, and the
 * first step is the most significant bit at the requested length.
 */
public final class WalshRhythm {
  private WalshRhythm() {}

  /**
   * Returns a rhythm of {@code |a|} steps (0 through 31). Negative {@code a}
   * complements the result. The absolute index wraps every {@code 2^|a|}.
   */
  public static int pattern(int a, int b) {
    int length = length(a);
    if (length == 0) return 0;
    int dimension = dimension(length);
    int rowCount = 1 << dimension;
    int index = (int) (Math.abs((long) b) & mask(length));
    int sequency = index & (rowCount - 1);
    int row = reverseLowBits(sequency ^ (sequency >>> 1), dimension);
    int corrections = index >>> (dimension + 1);
    boolean inverted = ((index & rowCount) != 0) ^ (a < 0);

    int result = 0;
    for (int step = 0; step < length; step++) {
      int bit = walshBit(row, step) ^ (inverted ? 1 : 0);
      if (!isAnchor(step)) {
        bit ^= corrections & 1;
        corrections >>>= 1;
      }
      result = (result << 1) | bit;
    }
    return result;
  }

  /**
   * Returns the unique index in one cycle for a pattern of {@code |a|} steps,
   * accounting for the sign of {@code a}.
   *
   * @throws IllegalArgumentException if the length is unsupported or the pattern
   *     is negative or does not fit the length
   */
  public static int index(int a, int pattern) {
    int length = length(a);
    int mask = mask(length);
    if (pattern < 0 || pattern > mask) {
      throw new IllegalArgumentException("Pattern must fit the requested rhythm length.");
    }
    if (length == 0) return 0;
    if (a < 0) pattern ^= mask;

    int dimension = dimension(length);
    int polarity = bitAt(pattern, length, 0);
    int row = 0;
    // At a power-of-two step, the Walsh entry reads one bit of the row number.
    for (int step = 1; step < length; step <<= 1) {
      if (bitAt(pattern, length, step) != polarity) row |= step;
    }

    int index = reverseLowBits(row, dimension);
    // Undo Gray encoding by XORing successive right shifts.
    for (int shifted = index >>> 1; shifted != 0; shifted >>>= 1) {
      index ^= shifted;
    }
    index |= polarity << dimension;
    int correctionBit = dimension + 1;
    for (int step = 0; step < length; step++) {
      if (!isAnchor(step)) {
        int correction = bitAt(pattern, length, step) ^ polarity ^ walshBit(row, step);
        index |= correction << correctionBit++;
      }
    }
    return index;
  }

  private static int length(int a) {
    if (a < -31 || a > 31) {
      throw new IllegalArgumentException("Rhythm length must be between 0 and 31 steps.");
    }
    return Math.abs(a);
  }

  private static int mask(int length) {
    return (int) ((1L << length) - 1);
  }

  // Number of bits needed for a column index in the padded Sylvester matrix.
  private static int dimension(int length) {
    return Integer.SIZE - Integer.numberOfLeadingZeros(length - 1);
  }

  private static int reverseLowBits(int value, int width) {
    return width == 0 ? 0 : Integer.reverse(value) >>> (Integer.SIZE - width);
  }

  private static int walshBit(int row, int step) {
    return Integer.bitCount(row & step) & 1;
  }

  private static boolean isAnchor(int step) {
    return (step & (step - 1)) == 0;
  }

  private static int bitAt(int pattern, int length, int step) {
    return (pattern >>> (length - 1 - step)) & 1;
  }
}
