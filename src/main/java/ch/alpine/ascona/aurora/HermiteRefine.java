// code by jph
package ch.alpine.ascona.aurora;

import ch.alpine.ascona.dat.GokartPosVel;
import ch.alpine.bridge.math.SI;
import ch.alpine.extern.Integers;
import ch.alpine.sophis.math.Do;
import ch.alpine.sophis.ref.d1h.HermiteSubdivision;
import ch.alpine.sophis.ref.d1h.TensorIteration;
import ch.alpine.sophus.lie.so2.So2Lift;
import ch.alpine.tensor.Rational;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;

class HermiteRefine {
  private final HermiteArrays hermiteArrays;
  private final int subdiv;
  private final Tensor origina;
  private final Tensor control;
  private final Scalar period;

  public HermiteRefine(HermiteArrays hermiteArrays, String name, int levels, int limit, int subdiv) {
    this.hermiteArrays = hermiteArrays;
    Integers.requirePositive(levels);
    this.subdiv = Integers.requirePositiveOrZero(subdiv);
    int stride = 1 << levels;
    control = GokartPosVel.INSTANCE.get(name, stride, limit).se2PosVel().points();
    int efflen = control.length();
    int effstr = 1 << subdiv;
    int length = hermiteArrays.equals(HermiteArrays.H2) //
        ? (efflen - 2) * effstr + 2 // 2^n (L - 2) + 2
        : (efflen - 1) * effstr + 1; // 2^n (L - 1) + 1
    origina = GokartPosVel.INSTANCE.get(name, 1, length).se2PosVel().points();
    control.set(new So2Lift(), Tensor.ALL, 0, 2);
    period = SI.SECONDS.equipWithUnit(Rational.of(stride, 50)); // 50 Hz is full resolution
  }

  Tensor result(Scalar p1, Scalar p2) {
    HermiteSubdivision hermiteSubdivision = hermiteArrays.hermiteSubdivision(p1, p2);
    TensorIteration tensorIteration = hermiteSubdivision.string(period, control);
    Tensor refined = Do.of(tensorIteration::iterate, subdiv);
    Integers.requireEquals(refined.length(), origina.length());
    return refined;
  }

  Tensor deltas(Scalar p1, Scalar p2) {
    return result(p1, p2).subtract(origina);
  }
}
