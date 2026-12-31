package name.ncg777.maths;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;

import java.util.BitSet;

import org.junit.Test;

import name.ncg777.maths.sequences.Sequence;
import name.ncg777.maths.sequences.Sequence.Combiner;
import name.ncg777.maths.sequences.Sequence.Operation;

public class WalshRhythmTests {
  @Test
  public void firstEightPatternsMatchTheSequencySortedHadamardRows() {
    var matrix = HadamardMatrix.getMatrix(3).sortSequency();
    for (int row = 0; row < 8; row++) {
      int expected = 0;
      int changes = 0;
      for (int step = 0; step < 8; step++) {
        int entry = matrix.get(row, step);
        expected = (expected << 1) | (entry < 0 ? 1 : 0);
        if (step > 0 && entry != matrix.get(row, step - 1)) changes++;
      }
      assertEquals(row, changes);
      assertEquals(expected, WalshRhythm.pattern(8, row));
      assertEquals(expected ^ 255, WalshRhythm.pattern(8, row + 8));
    }
  }

  @Test
  public void everyPatternOccursExactlyOnceAndRoundTripsForEitherSign() {
    for (int length = 1; length <= 12; length++) {
      int count = 1 << length;
      for (int a : new int[] {length, -length}) {
        var seen = new BitSet(count);
        for (int b = 0; b < count; b++) {
          int pattern = WalshRhythm.pattern(a, b);
          assertFalse(seen.get(pattern));
          seen.set(pattern);
          assertEquals(b, WalshRhythm.index(a, pattern));
          assertEquals(pattern, WalshRhythm.pattern(a, -b));
          assertEquals(pattern, WalshRhythm.pattern(a, b + count));
        }
        assertEquals(count, seen.cardinality());
      }
    }
  }

  @Test
  public void sequenceOperatorsExposeBothDirections() {
    var length = Sequence.parse("8");
    var byteValue = Sequence.parse("44");
    var index = Sequence.combine(Combiner.Recycle, Operation.WalshRhythmIndex, length, byteValue);
    assertEquals(Sequence.parse("18"), index);
    assertEquals(byteValue, Sequence.combine(Combiner.Recycle, Operation.WalshRhythm, length, index));
  }

  @Test
  public void handlesIntegerBoundaries() {
    for (int a : new int[] {31, -31}) {
      assertEquals(WalshRhythm.pattern(a, 0), WalshRhythm.pattern(a, Integer.MIN_VALUE));
      assertEquals(Integer.MAX_VALUE, WalshRhythm.index(a, WalshRhythm.pattern(a, Integer.MAX_VALUE)));
    }
    assertEquals(0, WalshRhythm.pattern(0, Integer.MIN_VALUE));
    assertEquals(0, WalshRhythm.index(0, 0));
    assertThrows(IllegalArgumentException.class, () -> WalshRhythm.pattern(Integer.MIN_VALUE, 0));
    assertThrows(IllegalArgumentException.class, () -> WalshRhythm.index(8, 256));
    assertThrows(IllegalArgumentException.class, () -> WalshRhythm.index(8, -1));
  }
}
