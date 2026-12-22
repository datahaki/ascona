package ch.alpine.ascona.aurora;

import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.api.TensorScalarFunction;
import ch.alpine.tensor.nrm.Vector1Norm;
import ch.alpine.tensor.nrm.Vector2Norm;
import ch.alpine.tensor.nrm.VectorInfinityNorm;
import ch.alpine.tensor.red.MeanSummaryStatistics;
import ch.alpine.tensor.red.ScalarSummaryStatistics;

enum TSFs {
  VECTOR_1_NORM(Vector1Norm::of),
  VECTOR_2_NORM(Vector2Norm::of),
  VECTOR_INF_NORM(VectorInfinityNorm::of),
  MEAN(t -> t.stream().collect(MeanSummaryStatistics.collector()).getMeanScalar()),
  STD_DEV(t -> t.stream().map(Scalar.class::cast).collect(ScalarSummaryStatistics.collector()).getStandardDeviation()),
  VARIANCE(t -> t.stream().map(Scalar.class::cast).collect(ScalarSummaryStatistics.collector()).getVariance()),
  //
  ;

  final TensorScalarFunction tsf;

  TSFs(TensorScalarFunction tsf) {
    this.tsf = tsf;
  }
}
