// code by jph
package ch.alpine.ascona.gbc;

import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.util.Fuse;
import ch.alpine.sophis.api.Genesis;
import ch.alpine.sophis.dv.MetricBiinvariant;
import ch.alpine.sophis.gbc.amp.Amplifiers;
import ch.alpine.sophis.gbc.it.IterativeAffineCoordinate;
import ch.alpine.sophis.gbc.it.IterativeTargetCoordinate;
import ch.alpine.sophis.var.InversePowerVariogram;
import ch.alpine.sophus.lie.rn.RGroup;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.api.TensorUnaryOperator;

@ReflectionMarker
public final class GenesisDequeParam {
  public transient Fuse fuse = Fuse.init();
  public Boolean lagrange = false;
  public Amplifiers amplifiers = Amplifiers.EXP;
  public Scalar beta = RealScalar.of(3);
  public Integer refine = 20;

  public final Genesis genesis() {
    int resolution = refine;
    TensorUnaryOperator tensorUnaryOperator = amplifiers.supply(beta);
    return lagrange //
        ? new IterativeTargetCoordinate( //
            new MetricBiinvariant(RGroup.INSTANCE).weighting(InversePowerVariogram.of(2)), //
            beta, resolution)
        : new IterativeAffineCoordinate(tensorUnaryOperator, resolution);
  }
}
