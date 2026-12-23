// code by jph
package ch.alpine.ascona.dat;

import java.util.List;

import ch.alpine.ascony.dat.Se2Pos;
import ch.alpine.ascony.dat.Se2PosHz;
import ch.alpine.ascony.msh.Thinning;
import ch.alpine.ascony.res.ResourceMapper;
import ch.alpine.bridge.math.SI;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.TensorMap;
import ch.alpine.tensor.alg.Differences;
import ch.alpine.tensor.api.TensorUnaryOperator;
import ch.alpine.tensor.red.Mean;

public enum GokartPos {
  INSTANCE;

  private final ResourceMapper resourceMapper = //
      ResourceMapper.of("ch/alpine/ascona/gokart/resource_index.vector");
  private final TensorUnaryOperator EXTRACT_POS = row -> row.extract(1, 4);

  public List<String> keys() {
    return resourceMapper.list();
  }

  public Se2PosHz get(String key, int stride, int limit) {
    Tensor tensor = Tensor.of(Thinning.stream(resourceMapper.importTensor(key), stride).limit(limit));
    /** @return quantity with unit Hz */
    Scalar samplingRate = SI.PER_SECOND.equipWithUnit( //
        Mean.ofVector(Differences.of(tensor.get(Tensor.ALL, 0))).reciprocal());
    return new Se2PosHz(new Se2Pos(TensorMap.of(EXTRACT_POS, tensor)), samplingRate);
  }
}
