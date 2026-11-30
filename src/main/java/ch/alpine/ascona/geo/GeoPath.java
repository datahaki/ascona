// code by jph
package ch.alpine.ascona.geo;

import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.sophis.api.GeoPosition;
import ch.alpine.sophus.hs.s.SnManifold;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Slash;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.AdjacentReduce;
import ch.alpine.tensor.api.TensorUnaryOperator;
import ch.alpine.tensor.red.Total;

@ReflectionMarker
public class GeoPath {
  public Tensor pathSeq = Tensors.empty();

  public boolean isEmpty() {
    return Tensors.isEmpty(pathSeq);
  }

  public Scalar distance() {
    TensorUnaryOperator tuo = GeoPosition::of;
    Tensor tensor = Slash.of(pathSeq, tuo);
    SnManifold snManifold = SnManifold.INSTANCE;
    AdjacentReduce adjacentReduce = new AdjacentReduce((p, q) -> snManifold.bilinearForm(p).norm(snManifold.tangentSpace(p).log(q)));
    Tensor parts = adjacentReduce.apply(tensor);
    // TODO magic const radius of Earth
    return Total.ofVector(parts).multiply(GeoPosition.EARTH_RADIUS);
  }
}
