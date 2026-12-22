// code by jph
package ch.alpine.ascona.aurora;

import ch.alpine.sophis.ref.d1h.Hermite1Subdivisions;
import ch.alpine.sophis.ref.d1h.Hermite2Subdivisions;
import ch.alpine.sophis.ref.d1h.Hermite3Subdivisions;
import ch.alpine.sophis.ref.d1h.HermiteHiConfig;
import ch.alpine.sophis.ref.d1h.HermiteLoConfig;
import ch.alpine.sophis.ref.d1h.HermiteSubdivision;
import ch.alpine.sophus.hs.HomogeneousSpace;
import ch.alpine.sophus.lie.se2.Se2CoveringGroup;
import ch.alpine.tensor.Rational;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.opt.nd.CoordinateBoundingBox;
import ch.alpine.tensor.sca.Chop;
import ch.alpine.tensor.sca.Clips;

enum HermiteArrays {
  H1 {
    @Override
    HermiteSubdivision hermiteSubdivision(Scalar p1, Scalar p2) {
      return Hermite1Subdivisions.of(HS_EXPONENTIAL, new HermiteLoConfig(p1, p2));
    }

    @Override
    CoordinateBoundingBox cbb() {
      return CoordinateBoundingBox.of( //
          Clips.interval(Rational.of(-3, 4), Rational.of(-1, 6)), // lambda
          Clips.interval(Rational.of(-2, 1), Rational.of(+5, 2))); // mu
    }
  },
  H2 {
    @Override
    HermiteSubdivision hermiteSubdivision(Scalar p1, Scalar p2) {
      return Hermite2Subdivisions.of(HS_EXPONENTIAL, new HermiteLoConfig(p1, p2));
    }

    @Override
    CoordinateBoundingBox cbb() {
      return CoordinateBoundingBox.of( //
          Clips.interval(Rational.of(-2, 1), Rational.of(+3, 1)), //
          Clips.interval(Rational.of(-1, 1), Rational.of(+2, 1)));
    }
  },
  H3 {
    @Override
    HermiteSubdivision hermiteSubdivision(Scalar p1, Scalar p2) {
      return Hermite3Subdivisions.of(HS_EXPONENTIAL, Chop._08, new HermiteHiConfig(p1, p2));
    }

    @Override
    CoordinateBoundingBox cbb() {
      return CoordinateBoundingBox.of( //
          Clips.interval(Rational.of(-1, 8), Rational.of(1, 8)), // theta
          Clips.interval(Rational.of(-1, 8), Rational.of(1, 8))); // omega
    }
  },
  //
  ;

  abstract HermiteSubdivision hermiteSubdivision(Scalar p1, Scalar p2);

  abstract CoordinateBoundingBox cbb();

  private static final HomogeneousSpace HS_EXPONENTIAL = Se2CoveringGroup.INSTANCE;
}
