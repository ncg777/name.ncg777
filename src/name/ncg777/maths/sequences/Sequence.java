package name.ncg777.maths.sequences;

import static com.google.common.math.IntMath.checkedPow;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.BiFunction;
import java.util.function.Function;

import org.apache.commons.collections4.bidimap.TreeBidiMap;

import com.google.common.base.Equivalence;
import com.google.common.base.Joiner;

import name.ncg777.computing.structures.CollectionUtils;
import name.ncg777.computing.structures.HomoPair;
import name.ncg777.computing.structures.IterableComparator;
import name.ncg777.maths.Matrix;
import name.ncg777.maths.Numbers;
import name.ncg777.maths.WalshRhythm;
import name.ncg777.maths.enumerations.PermutationEnumeration;
import name.ncg777.maths.numbers.BinaryNatural;
import name.ncg777.maths.relations.FiniteHomoRelation;
import name.ncg777.statistics.RandomNumberGenerator;

/**
 * The {@code Sequence} class represents a sequence of integers and extends 
 * {@code ArrayList<Integer>}. This class provides a variety of methods for mathematical
 * operations, sequence manipulation, and analysis commonly used in areas such as music
 * theory, statistics, and combinatorial mathematics.
 *
 * <p>Key functionalities include:</p>
 * <ul>
 * <li>Arithmetic operations: methods for generating sequences based on specified patterns 
 * including arpeggios, stair patterns, and others.</li>
 * <li>Transformations: methods for rotating, flipping, and permuting sequences, as well as 
 * generating new sequences derived from existing ones.</li>
 * <li>Statistical analysis: methods for calculating means, standard deviations, and 
 * frequency distributions of sequence elements.</li>
 * <li>Manipulations: methods to perform operations such as convolution, extraction, and 
 * holding of rhythms.</li>
 * <li>Mapping and Comparison: facilities to map between sequences and compare them based 
 * on various criteria.</li>
 * </ul>
 *
 * <p>The functionality of this class leverages collections and mathematical utilities to perform 
 * complex sequence operations efficiently. Additionally, the class supports generating random 
 * sequences under specific constraints.</p>
 *
 * <p>Instances of {@code Sequence} may represent rhythmic patterns, melodic lines, or numerical 
 * data collected in various contexts.</p>
 *
 * @author Nicolas Couture-Grenier
 */
public class Sequence extends ArrayList<Integer> implements Function<Integer,Integer>, Comparable<Sequence>, Serializable {
  private static final long serialVersionUID = 7765339983542999624L;
  
  public boolean isNatural() { return !this.parallelStream().anyMatch((n) -> n < 0); }
  
  public static final Equivalence<Sequence> UnderRotationEquivalence = new Equivalence<Sequence>() {
    @SuppressWarnings("null")
    @Override
    protected boolean doEquivalent(Sequence a, Sequence b) {
      return Sequence.equivalentUnderRotation(a, b);
    }

    @SuppressWarnings("null")
    @Override
    protected int doHash(Sequence t) {
      return t.getMininumRotation().hashCode();
    }
  };
  
  public ArrayList<Double> getSymmetries() {
    ArrayList<Double> o = new ArrayList<Double>();
    int n = this.size();
    for(int i=0;i<n*2;i++) {
      int axis = i/2;
      boolean found = true;
      if(i%2 == 0) {
        for(int j=0;j<(1+(n/2));j++) {
          if(this.get((axis + j)%n) != this.get((n + axis - j)%n)) {
            found = false;
            break;
          }
        }
      } else {
        for(int j=0;j<(1+(n/2));j++) {
          if(this.get((axis + j+1)%n) != this.get((n + axis - j)%n)) {
            found = false;
            break;
          }
        }
      }
      if(found) {
        o.add(Integer.valueOf(i).doubleValue()/2.0);
      }
    }
    
    return o;
  }
  
  public static enum ArpType
  {
    UP,
    DOWN,
    UPDOWN,
    DOWNUP,
    SIGMAUP,
    SIGMADOWN,
    OUTSIDE_IN,
    INSIDE_OUT,
    ASCEND_SKIP,
    DESCEND_SKIP
  }
  
  public static Sequence arp(ArpType arpType, int k) {
    return arp(arpType,k,false,false);
  }
  public static Sequence arp(ArpType arpType, int k, boolean repeatBottom, boolean repeatTop) {
    if(k < 2) { throw new RuntimeException("k<2"); }
    Sequence o = new Sequence();
    switch(arpType) {
      case UP:
        o = o.juxtapose(Sequence.stair(0, k, 1));
        if(repeatBottom) {
          o.add(0,0);
        }
        if(repeatTop) {
          o.add(k-1);
        }
        break;
      case DOWN:
        o = o.juxtapose(Sequence.stair(k-1, k, -1));
        if(repeatBottom) {
          o.add(0);
        }
        if(repeatTop) {
          o.add(0, k-1);
        }
        break;
      case UPDOWN:
        o = o.juxtapose(Sequence.stair(0, k, 1));
        if(repeatBottom) {
          o.add(0,0);
        }
        if(repeatTop) {
          o.add(k-1);
        }
        o = o.juxtapose(Sequence.stair(k-2, k-2,-1));
        break;
      case DOWNUP:
        o = o.juxtapose(Sequence.stair(k-1, k, -1));
        if(repeatBottom) {
          o.add(0);
        }
        if(repeatTop) {
          o.add(0, k-1);
        }
        o = o.juxtapose(Sequence.stair(1, k-2,1));
        break;
      case SIGMAUP:
        for(int i=0; i<k;i++) {
          o = o.juxtapose(Sequence.stair(0, i+1, 1));
        }
        break;
      case SIGMADOWN:
        for(int i=0; i<k;i++) {
          o = o.juxtapose(Sequence.stair(k-1, i+1, -1));
        }
        break;
      case OUTSIDE_IN:
        // Alternate from both extremes toward the center: 0, k-1, 1, k-2, 2, k-3, ...
        for(int i = 0; i < (k + 1) / 2; i++) {
          o.add(i);
          if(i != k - 1 - i) {
            o.add(k - 1 - i);
          }
        }
        if(repeatBottom) {
          o.add(0);
        }
        if(repeatTop) {
          o.add(k - 1);
        }
        break;
      case INSIDE_OUT:
        // From the center outward, alternating left and right: center, center+1, center-1, ...
        int center = (k - 1) / 2;
        o.add(center);
        for(int r = 1; r <= center; r++) {
          o.add(center + r);
          o.add(center - r);
        }
        if(k % 2 == 0) {
          o.add(k - 1);
        }
        if(repeatBottom) {
          o.add(0);
        }
        if(repeatTop) {
          o.add(k - 1);
        }
        break;
      case ASCEND_SKIP:
        // Even-indexed positions first (0, 2, 4, ...) then odd-indexed (1, 3, 5, ...)
        for(int i = 0; i < k; i += 2) o.add(i);
        for(int i = 1; i < k; i += 2) o.add(i);
        if(repeatBottom) {
          o.add(0, 0); // insert extra 0 (bottom) at the start of the sequence
        }
        if(repeatTop) {
          o.add(k - 1);
        }
        break;
      case DESCEND_SKIP:
        // Descending, skipping: (k-1, k-3, ...) then (k-2, k-4, ...)
        for(int i = k - 1; i >= 0; i -= 2) o.add(i);
        for(int i = k - 2; i >= 0; i -= 2) o.add(i);
        if(repeatBottom) {
          o.add(0);
        }
        if(repeatTop) {
          o.add(0, k - 1); // insert extra top value at the start (mirrors DOWN behavior)
        }
        break;
    }
    return o;
  }
  
  public static Sequence parse(String s) {
    String str0 = s.trim().replaceAll(",", "");
    if(str0.startsWith("[") && str0.endsWith("]")) {
      str0 = str0.substring(1, str0.length()-1);
    }
    String[] ss = str0.split("\\s+");
    
    Sequence output = new Sequence();
    for(String i : ss) {
      if(!i.trim().isEmpty()) { output.add(Integer.parseInt(i.trim()));}
    }
    return output;
  }
  
  public static Sequence stair(int o, int l, int a) {
      Sequence s = new Sequence();
      for(int i=0; i<l; i++) s.add(o+i*a);
      return s;
  }
  
  public static Sequence tri(int o, int l,  int a) { 
    return stair(o,l,a).juxtapose(stair(o+l*a,l,-a));
  }
  
  public FiniteHomoRelation<Integer> toRelation() {
    var o = new FiniteHomoRelation<Integer>();
    int i=0;
    for(var e : this) o.add(i++, e);
    return o;
  }
  
  public Sequence getMininumRotation() {
    Sequence s = this;
    for(int i=0;i<s.size();i++) {
      var t = this.rotate(i);
      if(t.compareTo(s) == -1) s = t;
    }
    return s;
  }

  public Sequence hold(BinaryNatural r) {
    int n = r.getN();
    int k = r.getK();
    
    if(k != this.size()) throw new RuntimeException("Sequence::hold invalid argument");
    Sequence o = new Sequence();
    int current = this.get(this.size()-1);
    int j = 0;
    for(int i=0; i<n ;i++) {
      if(r.get(i)) current = this.get(j++);
      o.add(current);
    }
    return o;
  }
  
  public Sequence extract(BinaryNatural r) {
    Sequence o = new Sequence();
    
    for(int i=0; i<r.getN();i++) {
      if(r.get(i)) o.add(this.get(i));
    }
    return o;
  }
  
  public Sequence absoluteTimeConvolve(BinaryNatural r, Sequence impulse) {
    return this.hold(r).convolveWith(impulse).extract(r);
  }
  
  public Sequence convolveWith(Sequence impulse) {
    Sequence o = new Sequence();
    for(int i=0;i<this.size();i++) o.add(0);
    
    for(int i=0; i<o.size(); i++) {
      for(int j=0; j<impulse.size(); j++) {
        int v = this.get(i)*impulse.get(j);
        o.set((i+j) % o.size(), 
          o.get((i+j) % o.size()) + v);
      }
    }
    return o;
  }
  
  public Sequence juxtapose(Sequence j) {
    Sequence s = new Sequence(this);
    s.addAll(j);
    return s;
  }
  
  public Sequence wrapseq(int p_min, int p_amp) {
    if(p_amp == 0) throw new RuntimeException("Sequence.wrapseq: amp must be non-zero");
    int d = 1;
    if(p_amp < 0) {
      d = -1;
      p_amp = Math.abs(p_amp);
    }
    final int dir = d;
    final int min = p_min;
    final int amp = p_amp;
    return this.apply(v -> min + Numbers.correctMod(v - min, amp) * dir);
  }
  
  public Sequence bounceseq(int p_min, int p_amp) {
    if(p_amp == 0) throw new RuntimeException("Sequence.bounceseq: amp must be non-zero");
    int d = 1;
    if(p_amp < 0) {
      d = -1;
      p_amp = Math.abs(p_amp);
    }
    final int dir = d;
    final int min = p_min;
    final int amp = p_amp;
    final int period = 2 * amp;
    return this.apply(v -> {
      int idx = Numbers.correctMod(v - min, period);
      return idx < amp ? min + idx * dir : min + (period - idx) * dir;
    });
  }
  
  public Sequence flip()
  {
    return subFlip(this, this.getMin(), this.getMax());
  }

  private static Sequence subFlip(Sequence s, int l, int h)
  {
    Sequence o = new Sequence();
    for(int i=0;i<s.size();i++)
    { 
      o.add(h-(s.get(i)-l));
    }
    return o;
  }
  
  public TreeMap<Integer, Integer> frequencyMap() {
    TreeMap<Integer, Integer> o = new TreeMap<>();
    for(int i: this.distinct()) {
      o.put(i, this.count(i));
    }
    return o;
  }

  public double entropy() {
    double o = 0.0;
    
    TreeMap<Integer, Integer> freqs = this.frequencyMap();
    
    for(int i: freqs.keySet()) {
      double p = ((double)freqs.get(i))/((double)this.size());
      o += p*Math.log(p);
    }
    
    o = (o==0.0?0.0:-o);
    return o;
  }
  
  public int sumOfPairwiseDistances() {
    int o = 0;
    
    for(int i=0;i<this.size();i++) {
      for(int j=i;j<this.size();j++) {
        o+= Math.abs(this.get(i) - this.get(j));
      }
    }
    return o;
  }
  
  public Sequence signs() {
    Sequence s = new Sequence();
    for(int i=0; i < this.size(); i++) {
      if(this.get(i) > 0) s.add(1);
      else if(this.get(i) < 0) s.add(-1);
      else s.add(0);
    }
    return s;
  }
  
  /**
   * Returns a sequence where each element has been multiplied by k.
   * 
   * @param k
   * @return Another sequence with elements being k*element
   */
  public Sequence multiply(int k) {
    Sequence s = new Sequence();

    for (int i = 0; i < this.size(); i++) {
      s.add(this.get(i) * k);
    }

    return s;
  }

  public Sequence applyMin(int k) {
    Sequence s = new Sequence();

    for (int i = 0; i < this.size(); i++) {
      s.add(Math.min(this.get(i),k));
    }

    return s;
  }
  
  public Sequence applyMax(int k) {
    Sequence s = new Sequence();

    for (int i = 0; i < this.size(); i++) {
      s.add(Math.max(this.get(i),k));
    }

    return s;
  }

  public Sequence apply(Function<Integer,Integer> f) {
    Sequence o = new Sequence();
    for(int i=0;i<this.size();i++) {
      o.add(f.apply(this.get(i)));
    }
    return o;
  }
  
  /**
   * Each row i of the output matrix correspond to a distinct value of the sequence. Each cell i,j
   * set to true means that the value at position j in the sequence is the i'th biggest.
   * 
   * @return
   */
  public Matrix<Boolean> decompose() {
    Map<Integer, Integer> om = mapOrdinalsUnipolar();
    int m = distinct().size();
    int n = this.size();
    Matrix<Boolean> mat = new Matrix<Boolean>(m, n);
    for (int j = 0; j < n; j++) {
      mat.set(om.get(get(j)), j, true);
    }
    return mat;
  }
  
  /**
   * Returns a sequence where each element has been raised to a power.
   * 
   * @param power
   * @return Another sequence with elements being pow(element, power)
   */
  public Sequence powExp(Integer power) {
    Sequence s = new Sequence();

    for (int i = 0; i < this.size(); i++) {
      s.add(checkedPow(this.get(i), power));
    }

    return s;
  }

  public Sequence addToEach(Sequence s) {
    int n = this.size()*s.size();
    Sequence o = new Sequence();
    for(int i=0;i<n;i++) {
      o.add(get(i%this.size())+s.get(i/this.size()));
    }
    return o;
  }
  
  public Sequence addToEach(int k) {
    Sequence output = new Sequence();
    for(Integer i : this) {
      output.add(i+k);
    }
    return output;
  }
  
  /**
   * Returns a sequence where each element the result of applying power with base as the base and
   * the original element as the exponent.
   * 
   * @param base
   * @return Another sequence with elements being pow(base, original_element)
   */
  public Sequence powBase(Integer base) {
    Sequence s = new Sequence();

    for (int i = 0; i < this.size(); i++) {
      s.add(checkedPow(base, this.get(i)));
    }

    return s;
  }
  
  public Sequence mapWithNextPermutation(){
    Set<Integer> d = distinct();
    int dsz = d.size();

    TreeBidiMap<Integer, Integer> uni = new TreeBidiMap<Integer, Integer>(
        mapOrdinalsUnipolar());
    int k=0;
    int i = 0;
    Integer[] permutation = new Integer[dsz];
    while(!d.isEmpty()) {
      int v = get(i++);
      if(d.contains(v)) {
        d.remove(v);
        int r = uni.get(v);
        permutation[k++] = r;
      }
    }
    
    Integer[] p1 = PermutationEnumeration.getNext(permutation);
    if(p1 == null) {
      return null;
    }
    Map<Integer,Integer> m = new TreeMap<Integer,Integer>();
    for(int j=0;j<dsz;j++){
      if(p1[j] != permutation[j]){
        m.put(uni.getKey(permutation[j]),uni.getKey(p1[j]));
      }
    }
    
    return map(m);
  }

  /**
   * Reverses a list.
   * 
   * @return Another sequence which is the reverse of this one.
   */
  public Sequence reverse() {
    Sequence r = new Sequence();

    for (int i = this.size() - 1; i >= 0; i--) {
      r.add(this.get(i));
    }

    return r;

  }
  
  
  /**
   * Rotates sequence 1 position to the right.
   * 
   * @return A new sequence.
   */
  public Sequence rotateRight() {
    return this.rotate(1);
  }

  /**
   * Rotates sequence 1 position to the left.
   * 
   * @return A new sequence.
   */
  public Sequence rotateLeft() {
    return this.rotate(-1);
  }

  /**
   * Rotates sequence n positions to the right. If n is negative, rotates -n positions to the left.
   * 
   * @param n may be any integer, even negative
   * @return A new sequence.
   */
  public Sequence rotate(int n) {
    return Sequence.from(CollectionUtils.rotate(this, n));
  }

  public Integer[] getArray(){
    Integer[] o = new Integer[size()];
    for(int i=0;i<size();i++) {
      o[i] = get(i);
    }
    return o;
  }
  /**
   * Finds the minimum of this sequence.
   * 
   * @return
   */
  public int getMin() {
    return this.stream().mapToInt(Integer::intValue).min()
        .orElseThrow(() -> new IllegalStateException("Cannot compute min of an empty sequence"));
  }

  /**
   * Finds the maximum of this sequence.
   * 
   * @return
   */
  public int getMax() {
    return this.stream().mapToInt(Integer::intValue).max()
        .orElseThrow(() -> new IllegalStateException("Cannot compute max of an empty sequence"));
  }

  /**
   * Calculates the mean of the sequence.
   * 
   * @return
   */
  public double getMean() {
    return this.stream().mapToInt(Integer::intValue).average().orElse(0.0);
  }

  /**
   * Calculates the standard deviation of the sequence.
   * 
   * @return
   */
  public double getStdDev() {
    double m = getMean();
    return Math.sqrt(this.stream().mapToDouble(v -> (v - m) * (v - m)).average().orElse(0.0));
  }

  public Sequence difference() {
    return Sequence.from(CollectionUtils.difference(this.toArray(new Integer[0])));
  }

  public Sequence cyclicalDifference() {
    return Sequence.from(CollectionUtils.cyclicalDifference(this.toArray(new Integer[0])));
  }
  
  public Sequence antidifference(int k) {
    return Sequence.from(CollectionUtils.antidifference(this.toArray(new Integer[0]), k));
  }
  public Sequence cyclicalAntidifference(int k) {
    return Sequence.from(CollectionUtils.cyclicalAntidifference(this.toArray(new Integer[0]), k));
  }
  /**
   * Construct a sequence from a list
   * 
   * @param p_arr
   */ 
  public Sequence(List<Integer> p_arr) {
    super(p_arr);
  }

  /**
   * Construct a sequence from an array
   * 
   * @param p_arr
   */
  public Sequence(Integer[] p_arr) {
    super();
    for(int i=0;i<p_arr.length;i++) add(p_arr[i]);
  }

  public Sequence(int[] p_arr) {
    this();
    for (int e : p_arr) {
      this.add(e);
    }
  }
  
  /*
  public Sequence(String s) {
    this();
    for (int i=0;i<s.length();i++) {
      this.add(Character.getNumericValue(s.charAt(i)));
    }
  }
  
  public boolean add(char c) {
    return this.add(Character.getNumericValue(c));
  }
  */
  
  /*
  public String toString(boolean interpretIntsAsChars) {
    StringBuilder sb = new StringBuilder();
    for(Integer n : this) {
      sb.append(Character.getNumericValue(n));
    }
    return sb.toString();
  }
  */
  
  /**
   * Empty constructor.
   */
  public Sequence() {
    super();
  }
  
  /**
   * Returns a sequence constructed from a list.
   * 
   * @param p_arr
   * @return
   */
  public static Sequence from(List<Integer> p_arr) {
    return new Sequence(p_arr);
  }

  /**
   * Returns a sequence constructed from an array.
   * 
   * @param p_arr
   * @return
   */
  public static Sequence from(Integer[] p_arr) {
    return new Sequence(Arrays.asList(p_arr));
  }

  /**
   * 
   * @return a TreeSet with all distinct elements of this sequence.
   */
  public Set<Integer> distinct() {
    return new TreeSet<Integer>(this);
  }

  /**
   * Counts the number of occurences of n in the sequence.
   * 
   * @param n
   * @return
   */
  public int count(int n) {
    int k = 0;
    for (int i = 0; i < this.size(); i++) {
      if (this.get(i).equals(n)) {
        k++;
      }
    }
    return k;
  }

  @Override
  public boolean equals(Object obj) {
    return super.equals(obj);
  }

  @Override
  public int hashCode() {
    return super.hashCode();
  }

  @Override
  public int compareTo(Sequence o) {
    return (new IterableComparator<Integer>()).compare(this, o);
  }

  @Override
  public String toString() {
    return this.toString(false);
  }
  public String toString(boolean asJson) {
    return asJson ? ("[" + Joiner.on(", ").join(this) + "]") : (Joiner.on(' ').join(this));
  }
  
  /**
   * @return The sum of the sequence.
   */
  public int sum() {
    return this.stream().mapToInt(Integer::intValue).sum();
  }

  /**
   * @return The offset of the first rotation that matches the sequence. Greater than one and at
   *         most the length.
   */
  public int getPeriod() {
    int p = this.size();

    for (int i = 1; i < this.size(); i++) {
      if (this.compareTo(this.rotate(i)) == 0) {
        p = i;
        break;
      }
    }
    return p;
  }
  
  public Sequence circularHoldNonZero() {
    Sequence o = new Sequence();
    for(int i:this) o.add(i);
    int last_non_zero = -1;
    for(int i=o.size();i>=0;i--) {
      if(o.get(i%o.size()) != 0) {
        last_non_zero = i%o.size();
        break;
      }
    }
    
    if(last_non_zero == -1) {
      for(int i=0;i<o.size();i++) {
        o.set(i, 1);
      }
      return o;
    }
    
    for(int i=0;i<o.size();i++) {
      if(o.get(i) == 0) {
        int k = 1;
        while(o.get((i-k+o.size())%o.size()) == 0) {
          k++;
        }
        int v = o.get((i-k+o.size())%o.size());
        for(int j=0;j<k;j++) {
          o.set(((i-j)+o.size())%o.size(), v);
        }
      }
    }
    return o;
  }
  
  /**
   * @return The difference between max and min + 1.
   */
  public int rangeSize() {
    int min = this.getMin();
    int max = this.getMax();
    return max - min + 1;
  }

  /**
   * Computes the map that maps elements of this sequence to their ordinal rank. The
   * smallest element becomes 0, second smallest 1, etc...
   * 
   * @return A map from distinct elements of the sequence to their rank. The smallest element
   *         becomes 0, second smallest 1, etc...
   */
  public TreeBidiMap<Integer, Integer> mapOrdinalsUnipolar() {
    TreeBidiMap<Integer, Integer> o = new TreeBidiMap<Integer, Integer>();
    Set<Integer> d =  this.distinct();
    
    int k = 1;
    for(Integer i : d) {
      o.put(i, k);
      k++;
    }
    return o;
  }

  /**
   * Converts the elements of this sequence to unipolar ordinals.
   * 
   * @see name.ncg777.maths.sequences.Sequence#mapOrdinalsUnipolar()
   * @return
   */
  public Sequence asOrdinalsUnipolar() {
    return this.map(mapOrdinalsUnipolar());
  }

  /**
   * Computes the map that maps elements of this sequence to their bipolar ordinal rank. A map from
   * distinct elements of the sequence to their rank. Negative and positive elements maps
   * respectively to negative and positive. Absolute ordinal values correspond to their order in the
   * sorted list of absolute values.
   * 
   * @see name.ncg777.maths.sequences.Sequence#mapOrdinalsBipolar()
   * @return
   */
  public TreeBidiMap<Integer, Integer> mapOrdinalsBipolar() {
    TreeBidiMap<Integer, Integer> o = new TreeBidiMap<Integer, Integer>();
    o.put(0, 0);
    Set<Integer> d =  this.distinct();
    TreeSet<Integer> abs_d = new TreeSet<Integer>();
    
    for(Integer i : d) {
      abs_d.add(Math.abs(i));
    }
    abs_d.remove(0);
    int k = 1;
    for(Integer i: abs_d) {
      o.put(i, k);
      o.put(-i, -k);
      k++;
    }
    return o;
  }

  /**
   * Converts the elements of this sequence to bipolar ordinals.
   * 
   * @see name.ncg777.maths.sequences.Sequence#mapOrdinalsBipolar()
   * @return
   */
  public Sequence asOrdinalsBipolar() {
    return this.map(mapOrdinalsBipolar());
  }

  public TreeMap<Integer, Sequence> getIntervalVectors() {
    return CollectionUtils.calcIntervalVector(this);
  }

  public TreeMap<Integer, BinaryNatural> getBinaryWords() {

    TreeMap<Integer, BinaryNatural> output = new TreeMap<>();
    TreeSet<Integer> t = new TreeSet<Integer>();

    t.addAll(this);

    Iterator<Integer> i = t.iterator();

    while (i.hasNext()) {
      int v = i.next();
      Boolean[] b = new Boolean[this.size()];
      for (int j = 0; j < this.size(); j++) {
        b[j] = this.get(j).equals(v);
      }
      
      output.put(v, new BinaryNatural(b));
    }
    return output;
  }
  
  public Sequence map(Sequence s) {
    TreeMap<Integer, Integer> t = new TreeMap<>();
    for(int i=0;i<s.size();i++) {
      t.put(i, s.get(i));
      if(i > 0) t.put(-i, -s.get(i));
    }
    return Sequence.map(this, t);
  }
  
  public Sequence map(Map<Integer, Integer> i) {
    return Sequence.map(this, i);
  }

  public Sequence permutate(Sequence s) {
    //if(s.distinct().size() != this.size() || s.getMin() != 0 || s.getMax() != this.size()-1) {
    //  throw new RuntimeException("Invalid permutation");
    //}
    Sequence o = new Sequence();
    for(int i=0;i<s.size();i++) {
      o.add(this.get(s.get(i)));
    }
    return o;
  }
  
  /**
   * Inserts element v in a random position of this sequence.
   * 
   * @param v
   */
  public void addAtRandom(Integer v) {
    int p = RandomNumberGenerator.nextInt(size() + 1);
    this.add(p, v);
  }

  /**
   * @return A copy of this sequence.
   */
  public Sequence copy() {
    Sequence o = new Sequence();
    for (int i = 0; i < this.size(); i++) {
      o.add(this.get(i));
    }
    return o;
  }

  /**
   * Returns a new sequence with n elements randomly removed from it.
   * 
   * @param n
   * @return
   */
  public Sequence rndRemove(int n) {
    Sequence o = this.copy();
    if (n <= 0) {
      return o;
    }

    int p = 0;
    for (int i = 0; i < n; i++) {
      p = RandomNumberGenerator.nextInt(o.size());
      o.remove(p);
    }

    return o;

  }

  /**
   * Returns a new sequence with n elements randomly added to it.
   * 
   * @param n
   * @return
   */
  public Sequence rndAdd(int n) {
    Sequence o = this.copy();
    if (n <= 0) {
      return o;
    }

    int m = (int) Math.round(o.getMean());
    int s = (int) Math.round(o.getStdDev());

    int sz = o.size();
    int v = 0;
    int p = 0;
    for (int i = 0; i < n; i++) {
      v = (int) Math.round((RandomNumberGenerator.nextGaussian() * s) + m);
      p = RandomNumberGenerator.nextInt(sz + 1 + i);
      o.add(p, v);
    }
    return o;

  }

  /**
   * Applies a mapping on a sequence.
   * 
   * @param s The sequence
   * @param m The map
   * @return
   */
  public static Sequence map(Sequence s, Map<Integer, Integer> m) {
    Sequence output = new Sequence();

    for (int x = 0; x < s.size(); x++) {
      output.add(m.get(s.get(x)));
    }
    return output;

  }

  public boolean existsMapTo(Sequence s) {
    return mapTo(s) != null;
  }

  /**
   * @param s The sequence to which a map is seeked
   * @return A map that map this sequence into sequence s or null if it does not exists.
   */
  public Map<Integer, Integer> mapTo(Sequence s) {
    var mapping = new TreeMap<Integer, Integer>();

    if (size() != s.size()) {
      return null;
    }
    int n = size();
    int a;
    int b;
    for (int i = 0; i < n; i++) {
      a = get(i);
      b = s.get(i);
      if (mapping.containsKey(a) && mapping.get(a) != b) {
        mapping.clear();
        return null;
      }
      if (!mapping.containsKey(a)) {
        mapping.put(a, b);
      }
    }
    return mapping;
  }

  /**
   * Returns the rotation offset that turns a into b if it exists.
   * 
   * @param a Sequence
   * @param b Sequence
   * @return Integer i such that a.rotate(i) == b or null if it does not exist
   */
  public static Integer equivalenceShift(Sequence a, Sequence b) {
    if (a.size() != b.size()) {
      return null;
    }

    for (int i = 0; i < a.size(); i++) {
      if (b.equals(a.rotate(i))) {
        return i;
      }
    }
    return null;
  }

  /**
   * @param a Sequence
   * @param b Sequence
   * @return True if there exists a rotation of a that is equivalent to b.
   */
  public static boolean equivalentUnderRotation(Sequence a, Sequence b) {
    return equivalenceShift(a, b) != null;
  }
  
  

  /**
   * Compares sequences backwards from the end and return the opposite of the result of comparison.
   */
  public static class ReverseComparator implements Comparator<Sequence> {
    /**
     * Compares sequences backwards from the end and return the opposite of the result of
     * comparison.
     */
    @Override
    public int compare(Sequence o1, Sequence o2) {
      return (-1) * IterableComparator.reverseCompare(o1, o2);
    }

  }

  public static Sequence genRnd(int vl, int amp, int sum, int maxamp, boolean ex0) {
    return Sequence.genRnd(vl, amp,sum, maxamp, ex0, null);
  }

  /**
   * Generates a random sequence.
   * 
   * @param vl the number of elements
   * @param amp the maximum difference between 2 successive elements
   * @param sum the las value of the sequence
   * @param maxamp the maximum amplitude of the sequence
   * @param ex0 exclude zero, that means values subsequent values will all be different
   * @return
   */
  public static Sequence genRnd(int vl, int amp, int sum, int maxamp, boolean ex0, Integer start) {
    if (vl <= 1 || amp < 1 || maxamp < 2 || (ex0 && maxamp < 2) || (Math.abs(sum) >= maxamp)
        || (amp == 1 && ex0 && (vl % 2) == 0 && (sum % 2) == 0)) {
      throw new RuntimeException("Sequence : genRnd check parameters.");
    }

    //vl = vl - 1;
    Sequence t = new Sequence();

    int currval = sum;

    t.add(currval);

    Sequence o = new Sequence();
    ArrayList<Integer> possibles = new ArrayList<Integer>();
    outside: while (true) {

      if (t.size() < (vl)) {

        inside: while (true) {
          possibles.clear();

          for (int i = -amp; i <= amp; i++) {
            if ((Math.abs(currval + i) < maxamp) && (i != 0 || !ex0)) {
              possibles.add(i);
            }
          }
          if (possibles.isEmpty()) {
            o.clear();
            t.clear();
            currval = sum;
            t.add(currval);
            break inside;
          }
          double[] weights = new double[possibles.size()];
          for(int i=0;i<weights.length;i++) {
            weights[i] = 1.0/(double)((1+t.count(currval + possibles.get(i)))*Numbers.factorial(Math.abs(possibles.get(i))));
          }
          
          t.add(possibles.size() == 1 ? possibles.get(0) : CollectionUtils.chooseAtRandomWithWeights(possibles, weights) + currval);

          currval = t.get(t.size() - 1);

          break inside;
        }
      } else {
        o = t.reverse();
        if (start == null || (start != null && o.get(0) == start)) {
          break outside;
        } else {
          t.clear();
          o.clear();
          currval = sum;
          t.add(currval);
        }
      }
    }
    return o;
  }
  /***
   * 
   * 
   * @param R
   * @param amp
   * @param maxamp
   * @param addF
   * @param addS
   * @return
   */
  public static Sequence genRndOnRhythm(BinaryNatural R, int amp, int maxamp, boolean addF, boolean addS) {
    Sequence o = new Sequence();
    int n = R.getN();
    Sequence rhythmCompositionSequence = R.getComposition().asSequence();
    TreeMap<Integer, Integer> seg = new TreeMap<>();
    TreeSet<Integer> F = Numbers.factors(n);
    F.remove(1); F.remove(n);
    
    TreeMap<Integer,Integer> I = new TreeMap<>();
    TreeMap<Integer,HomoPair<Integer>> h = new TreeMap<>();
    TreeMap<HomoPair<Integer>, TreeMap<Integer,Sequence>> s = new TreeMap<>();
    TreeMap<Integer, TreeMap<Integer, Integer>> coordf = new TreeMap<>();
    TreeMap<Integer,Sequence> epsf = new TreeMap<>();
    
    int rhythmCompositionSequenceSize = rhythmCompositionSequence.size();
    
    TreeMap<Integer, Integer> cs = new TreeMap<>();
    TreeMap<Integer, Integer> V = new TreeMap<>();
    
    
    //Generating the factor sequence
    int nbFactors = 1+RandomNumberGenerator.nextInt((F.size()%2 == 0 ? F.size()/2 : (F.size()+1)/2)-1);
    Sequence F2 = new Sequence();
    
    for(int i=0; i<nbFactors;i++) {
      double[] weights = new double[F.size()];
      int j = 0;
      for(int _f : F) { weights[j++] = Math.exp(-Math.abs(Math.sqrt(n) - (double) _f)); }
      int f = F.size() == 1 ? F.first() : CollectionUtils.chooseAtRandomWithWeights(F, weights);
      int kp = n / f;
      F.remove(f);
      F.remove(kp);
      F2.add(f);
      int _sum = RandomNumberGenerator.nextInt(maxamp);
      epsf.put(f, Sequence.genRnd(kp, amp, _sum, maxamp, true));
    }
    
    int d=0;
    int c=0;
    int acc=0;
    
    for(int i=0; i<F2.size();i++) {
      int f = F2.get(i);
      coordf.put(f, new TreeMap<>());
      acc = 0;
      for(int j=0; j<rhythmCompositionSequenceSize;j++) {
        coordf.get(f).put(j, (int)Math.floor((double) acc / (double)f));
        acc += rhythmCompositionSequence.get(j);
      }
    }
    
    acc = 0;
    
    cs.put(0,0);
    V.put(0, rhythmCompositionSequence.get(0));
    for(int i=0; i<rhythmCompositionSequenceSize; i++) {
      if(i != 0 && rhythmCompositionSequence.get(i) != rhythmCompositionSequence.get(i-1)) {
        c++; 
        cs.put(c, 0);
        V.put(c, rhythmCompositionSequence.get(i));
        d=0;
      }
      seg.put(i, c);
      cs.put(c, cs.get(c)+1);
      I.put(i, d++);
      acc += rhythmCompositionSequence.get(i);
    }
    
    Sequence seqepsc = new Sequence();
    for(int i=0; i<=c;i++) {
      
      var pair = HomoPair.makeHomoPair(cs.get(i), V.get(i));
      h.put(i, pair);
      if(!s.containsKey(pair)) {
        s.put(pair, new TreeMap<>());
      }
    }
    
    Sequence _s0 = new Sequence();
    _s0.add(0);
    
    int szs = s.size();
    int __i=0;
    Sequence seqs = szs <= 1 ? _s0 : Sequence.genRnd(szs, amp, 0, maxamp, true);
    for(HomoPair<Integer> pair : s.keySet()) {
      
      Sequence sequence0 = new Sequence();
      sequence0.add(seqs.get(__i));
      
      int j=0;
      Sequence plainSeq = pair.getFirst() == 1 ? sequence0 : Sequence.genRnd(pair.getFirst(), amp, seqs.get(__i), maxamp, true);
      
      s.get(pair).put(j++, plainSeq);
      int pk = plainSeq.size();
      if(pk > 1) {
        s.get(pair).put(j++, plainSeq.reverse());
        TreeSet<Integer> pf = Numbers.factors(pk);
        pf.remove(pk);
        pf.remove(1);
        
        for(int _f : pf) {
          for(int u=_f;u<pk;u+=_f) {
            s.get(pair).put(j++, plainSeq.rotate(u));
            s.get(pair).put(j++, plainSeq.rotate(u).reverse());
            s.get(pair).put(j++, plainSeq.rotate(u).flip());
            s.get(pair).put(j++, plainSeq.rotate(u).reverse().flip());
          }
        }
      }
      __i++;
    }
    
    for(int i=0; i<=c;i++) {
      seqepsc.add(RandomNumberGenerator.nextInt(s.get(h.get(i)).size()));
    }
    
    // Adding it up
    for(int i=0;i<rhythmCompositionSequenceSize;i++) {
      int v = 0;
      int _c = seg.get(i);
      if(addS) v += s.get(h.get(_c)).get(seqepsc.get(_c)).get(I.get(i));
      
      if(addF) {
        for(int j=0; j<nbFactors;j++) {
          int _f = F2.get(j);
          v += epsf.get(_f).get(coordf.get(_f).get(i));
        }
      }
      
      o.add(v);
    }
    return o;
  }
  @Override
  public Integer apply(Integer t) {
    return this.get(t);
  }
  
  private static Map<Operation,BiFunction<Integer, Integer, int[]>> ops;
  public static enum Combiner {
    Product,
    SwappedProduct,
    Convolution,
    Triangular,
    SwappedTriangular,
    Recycle,
    Divisive,
    Apply,
    MixedRadix,
  }
  
  public static enum Operation {
    Add,
    Subtract,
    Multiply,
    Divide,
    X,
    Y,
    Power,
    Log,
    Min,
    Max,
    Modulo,
    Bounce,
    Distance,
    And,
    Nand,
    Or,
    Nor,
    Implication,
    ReverseImplication,
    Xor,
    Xnor,
    ShiftBits,
    ProjectBits,
    LCM,
    GCD,
    Equal,
    NotEqual,
    LessThan,
    LessThanOrEqual,
    GreaterThan,
    GreaterThanOrEqual,
    CantorIntervalBinaryNumber,
    PermuteBits,
    HardThreshold,
    RandInt,
    IterateBetween,
    Bits,
    Trits,
    WalshRhythm,
    WalshRhythmIndex,
  }
  
  private static int maxBinaryDigits(int a, int b) {
    int absA = Math.abs(a);
    int absB = Math.abs(b);
    // Special case: 0 requires 1 digit
    int digitsA = absA == 0 ? 1 : (int) (Math.floor(Math.log(absA) / Math.log(2)) + 1);
    int digitsB = absB == 0 ? 1 : (int) (Math.floor(Math.log(absB) / Math.log(2)) + 1);
    return Math.max(digitsA, digitsB);
  }
  
  private static int applyBitwise(
      int x,
      int y,
      java.util.function.BiFunction<Boolean, Boolean, Boolean> op
  ) {
      int nbdigits = maxBinaryDigits(x, y);
      int[] bx = Numbers.toBinary(x, nbdigits);
      int[] by = Numbers.toBinary(y, nbdigits);
  
      // Map -1/1 to true, 0 to false
      boolean[] boolx = new boolean[nbdigits];
      boolean[] booly = new boolean[nbdigits];
      for (int i = 0; i < nbdigits; i++) {
          boolx[i] = bx[i] != 0;
          booly[i] = by[i] != 0;
      }
  
      // Apply the boolean operation bitwise
      boolean[] resultBool = new boolean[nbdigits];
      for (int i = 0; i < nbdigits; i++) {
          resultBool[i] = op.apply(boolx[i], booly[i]);
      }
  
      // Map booleans back to 1 (true) and 0 (false)
      int[] resultBits = new int[nbdigits];
      for (int i = 0; i < nbdigits; i++) {
          resultBits[i] = resultBool[i] ? 1 : 0;
      }
  
      int signX = Integer.signum(x);
      signX = signX == 0 ? 1 : signX;
  
      int signY = Integer.signum(y);
      signY = signY == 0 ? 1 : signY;
  
      // The sign is the product of the signs of x and y
      int sign = signX * signY;
  
      // Convert back to integer
      int result = sign * Numbers.fromBinary(resultBits);
  
      return result == -0 ? 0 : result;
  }
  
  private static int projectBits(int a, int b) {
    int absA = Math.abs(a);
    int absB = Math.abs(b);
    
    int nbDigits = absB == 0 ? 1 : (int) (Math.floor(Math.log(absB) / Math.log(2)) + 1);
    
    var binA = Numbers.toBinary(absA, nbDigits);
    var binB = Numbers.toBinary(absB, nbDigits);
    
    int[] oArr = new int[nbDigits];
    Arrays.fill(oArr, 0);
    
    int cursor = 0;
    for(int i=nbDigits-1;i>=0;i--) {
      if(binB[i] == 1) {
        if(cursor < binA.length && binA[nbDigits-cursor++-1] == 1) {
          oArr[i] = 1; 
        }
      }
    }
    
    int o = Numbers.fromBinary(oArr);
    
    int signA = Integer.signum(a);
    signA = signA == 0 ? 1 : signA;

    int signB = Integer.signum(b);
    signB = signB == 0 ? 1 : signB;

    // The sign is the product of the signs of x and y
    int sign = signA * signB;
    
    return o * sign;
  }
  
  /**
  * Shifts the bits of a number left or right using Numbers.toBinary and Numbers.fromBinary.
  * @param n The number to shift.
  * @param positions The number of positions to shift (positive = left, negative = right).
  * @return The shifted number.
  */
  private static int shift(int n, int positions) {
     if (positions == 0) return n;
     if (positions > 0) {
         return (int) (n * Math.pow(2, positions));
     } else {
         // Arithmetic shift for negative numbers, logical for positive
         if (n >= 0) {
             return (int) Math.floor(n / Math.pow(2, -positions));
         } else {
             return (int) -Math.floor(Math.abs(n) / Math.pow(2, -positions));
         }
     }
  }
  
  static {
    ops = new TreeMap<Operation,BiFunction<Integer,Integer,int[]>>();
    
    ops.put(Operation.Add, (x,y) -> new int[] {x+y});
    ops.put(Operation.Subtract, (x,y) -> new int[] {x-y});
    ops.put(Operation.Multiply, (x,y) -> new int[] {x*y});
    ops.put(Operation.Divide, (x,y) -> new int[] {x/y});
    ops.put(Operation.X, (x,y) -> new int[] {x});
    ops.put(Operation.Y, (x,y) -> new int[] {y});
    ops.put(Operation.Power, (x,y) -> new int[] {(int)Math.round(Math.pow(x,y))});
    ops.put(Operation.Log, (x,y) -> new int[] {(int)Math.floor(Math.log(x)/Math.log(y))});
    ops.put(Operation.Min, (x,y) -> new int[] {Math.min(x,y)});
    ops.put(Operation.Max, (x,y) -> new int[] {Math.max(x,y)});
    ops.put(Operation.Modulo, (x,y) -> new int[] {x%y});
    ops.put(Operation.Bounce, (x,y) -> new int[] {x%(2*y) <= y ? x%(2*y) : ((2*y)-(x%(2*y)))});
    ops.put(Operation.Distance, (x,y) -> new int[] {Math.abs(y-x)});
    ops.put(Operation.And, (x, y) -> new int[] {applyBitwise(x,y, (a,b) -> a && b)});
    ops.put(Operation.Nand, (x, y) -> new int[] {applyBitwise(x,y, (a,b) -> !(a && b))});
    ops.put(Operation.Or, (x, y) -> new int[] {applyBitwise(x,y, (a,b) -> a || b)});
    ops.put(Operation.Nor, (x, y) -> new int[] {applyBitwise(x,y, (a,b) -> !(a || b))});
    ops.put(Operation.Implication, (x, y) -> new int[] {applyBitwise(x,y, (a,b) -> (!a) || b)});
    ops.put(Operation.ReverseImplication, (x, y) -> new int[] {applyBitwise(x,y, (a,b) -> (!b) || a)});
    ops.put(Operation.Xor, (x, y) -> new int[] {applyBitwise(x,y, (a,b) -> a != b)});
    ops.put(Operation.Xnor, (x, y) -> new int[] {applyBitwise(x,y, (a,b) -> a == b)});
    ops.put(Operation.ShiftBits, (x, y) -> new int[] {shift(x, y)});
    ops.put(Operation.LCM, (x,y) -> new int[] {(int)Numbers.lcm(x, y)});
    ops.put(Operation.GCD, (x,y) -> new int[] {(int)Numbers.gcd(x, y)});
    ops.put(Operation.Equal, (x,y) -> new int[] {x==y ? 1 :0});
    ops.put(Operation.NotEqual, (x,y) -> new int[] {x!=y ? 1 :0});
    ops.put(Operation.LessThan, (x,y) -> new int[] {x<y ? 1 :0});
    ops.put(Operation.LessThanOrEqual, (x,y) -> new int[] {x<=y ? 1 :0});
    ops.put(Operation.GreaterThan, (x,y) -> new int[] {x>y ? 1 :0});
    ops.put(Operation.GreaterThanOrEqual, (x,y) -> new int[] {x>=y ? 1 :0});
    ops.put(Operation.CantorIntervalBinaryNumber, (x,y) -> new int[] {Numbers.cantorIntervalBinaryNumber(x, y)});
    ops.put(Operation.WalshRhythm, (a,b) -> new int[] {WalshRhythm.pattern(a, b)});
    ops.put(Operation.WalshRhythmIndex, (a,pattern) -> new int[] {WalshRhythm.index(a, pattern)});
    ops.put(Operation.PermuteBits, (x,y) -> new int[] {Numbers.permuteBits(x, y)});
    ops.put(Operation.HardThreshold, (x, y) -> new int[] {Math.abs(x) > Math.abs(y) ? 0 : x});
    ops.put(Operation.RandInt, (x, y) -> {
      int min = Math.min(x, y);
      int max = Math.max(x, y);
      if (min == max) return new int[] {min};
      return new int[] {RandomNumberGenerator.nextInt(max - min + 1) + min};
    });
    ops.put(Operation.ProjectBits, (x, y) -> new int[] {projectBits(x, y)});
    ops.put(Operation.IterateBetween, (x,y) -> {
      int d = y-x;
      int delta = 1;
      if(y<x) delta = -1;
      int[] o = new int[d];
      for(int j=0;j<d;j++) {
        o[j] = x+j*delta;
      }
      return o;
    });
    ops.put(Operation.Bits, (x,y) -> Numbers.toBinary(x, y));
    ops.put(Operation.Trits, (x,y) -> Numbers.toBalancedTernary(x, y));
  }

  public static Sequence combine(Combiner combiner, Operation operation, Sequence x, Sequence y) {
    var o = new Sequence();
    var operationFn = ops.get(operation);
    int lcm = (int)Numbers.lcm(x.size(),y.size());
    switch (combiner) {
      case Apply:
        for (int i = 0; i < y.size(); i++) {
          int index = y.get(i);
          while(index < 0) index+=x.size();
          while(index >= x.size()) index-=x.size();
          o.addAll(new Sequence(operationFn.apply(x.get(index), y.get(i % y.size()))));
        }
        break;
      case Recycle:
        for (int i = 0; i < lcm; i++) { 
            o.addAll(new Sequence(operationFn.apply(x.get(i%x.size()), y.get(i%y.size()))));
        }
        break;
      case Divisive:
        for (int i = 0; i < lcm; i++) { 
            o.addAll(new Sequence(operationFn.apply(x.get(i/(lcm/x.size())), y.get(i/(lcm/y.size())))));
        }
        break;
      case Product:
        for (int i = 0; i < x.size(); i++) {
          for (int j = 0; j < y.size(); j++) {  
              o.addAll(new Sequence(operationFn.apply(x.get(i), y.get(j))));
          }
        }
        break;
      case SwappedProduct:
        for (int j = 0; j < y.size(); j++) { 
          for (int i = 0; i < x.size(); i++) {
              o.addAll(new Sequence(operationFn.apply(x.get(i), y.get(j))));
          }
        }
        break;
      case Convolution:
        for (int i = 0; i < x.size(); i++) o.add(0);
        for (int i = 0; i < o.size(); i++) {
            for (int j = 0; j < y.size(); j++) {
              var v = operationFn.apply(x.get(i), y.get(j));
              for(int k=0;k<v.length;k++) {
                  o.set((i + j + k) % o.size(),
                      o.get((i + j + k) % o.size()) + v[k]);
              }
              
            }
        }
        break;
      case Triangular:
        for (int i = 0; i < x.size(); i++) {
          for (int j = 0; j < y.size(); j++) {
            if (j<=i) {
              o.addAll(new Sequence(operationFn.apply(x.get(i), y.get(j))));
            }
          }
        }
        break;
      case SwappedTriangular:
        for (int j = 0; j < y.size(); j++) {
          for (int i = 0; i < x.size(); i++) {
            if (i<=j) {
              o.addAll(new Sequence(operationFn.apply(x.get(i), y.get(j))));
            }
          }
        }
        break;
      case MixedRadix: 
        // This list will collect each combination
        List<int[]> result = new ArrayList<>();
        // Initialize the current combination with zeros
        int[] current = new int[x.size()];

        while (true) {
            result.add(Arrays.copyOf(current, current.length));

            boolean allMatched = true;
            for (int i = 0; i < x.size(); i++) {
                if (Math.abs(current[i]) != Math.abs(x.get(i) - 1)) {
                    allMatched = false;
                    break;
                }
            }
            if (allMatched) {
                break;
            }

            for (int i = 0; i < x.size(); i++) {
                if (x.get(i) == 0) break;
                if (Math.abs(current[i]) < Math.abs(x.get(i) - 1)) {
                    current[i] += (x.get(i) < 0) ? -1 : 1;
                    break;
                } else {
                    current[i] = 0;
                }
            }
        }

        if (operationFn != null) {
            for (int[] row : result) {
                int combined = 0;
                for (int index = 0; index < row.length; index++) {
                    combined += new Sequence(operationFn.apply(row[index], y.get(index % y.size()))).sum();
                }
                o.add(combined);
            }
        }
        break;
      default:
        throw new IllegalArgumentException();
    }
    return o;
  }
  
}
