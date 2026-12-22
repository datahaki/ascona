// code by jph
package ch.alpine.ascona.dat;

import java.util.List;

import ch.alpine.ascony.dat.Se2PosVel;
import ch.alpine.ascony.dat.Se2PosVelHz;
import ch.alpine.ascony.msh.Thinning;
import ch.alpine.ascony.res.ResourceMapper;
import ch.alpine.bridge.math.SI;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.TensorMap;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Differences;
import ch.alpine.tensor.api.TensorUnaryOperator;
import ch.alpine.tensor.red.Mean;

/** Columns:
 * time
 * px
 * py
 * pangle
 * quality
 * vx
 * vy
 * vangle */
public enum GokartPosVel {
  INSTANCE;

  private final ResourceMapper resourceMapper = //
      ResourceMapper.of("ch/alpine/ascona/gokart/tpqv/resource_index.vector");
  private final TensorUnaryOperator EXTRACT_POS = row -> row.extract(1, 4);
  private final TensorUnaryOperator EXTRACT_VEL = row -> row.extract(5, 8).maps(SI.PER_SECOND::equipWithUnit);
  private final TensorUnaryOperator EXTRACT = row -> Tensors.of( //
      EXTRACT_POS.apply(row), //
      EXTRACT_VEL.apply(row));

  public List<String> keys() {
    return resourceMapper.list();
  }

  /** @param key for instance "50Hz/20190604T115206_01.csv"
   * @param limit
   * @return */
  public Se2PosVelHz get(String key, int stride, int limit) {
    Tensor tensor = Tensor.of(Thinning.stream(resourceMapper.importTensor(key), stride).limit(limit));
    Scalar samplingRate = SI.PER_SECOND.equipWithUnit( //
        Mean.ofVector(Differences.of(tensor.get(Tensor.ALL, 0))).reciprocal());
    return new Se2PosVelHz(new Se2PosVel(TensorMap.of(EXTRACT, tensor)), samplingRate);
  }

  public Se2PosVelHz get(String key, int limit) {
    return get(key, 1, limit);
  }
}
