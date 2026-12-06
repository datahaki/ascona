// code by jph
package ch.alpine.ascona.dv;

import ch.alpine.sophis.dv.Biinvariant;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.TensorMap;
import ch.alpine.tensor.lie.Symmetrize;

enum StaticHelper {
  ;
  public static Tensor distanceMatrix_symmetrized(Biinvariant biinvariant, Tensor sequence) {
    return Symmetrize.of(distanceMatrix(biinvariant, sequence));
  }

  public static Tensor distanceMatrix(Biinvariant biinvariant, Tensor sequence) {
    return TensorMap.of(biinvariant.relative_distances(sequence).sunder(), sequence);
  }
}
