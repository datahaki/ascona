// code by jph
package ch.alpine.ascona.geo;

import java.time.format.DateTimeFormatter;

import ch.alpine.bridge.math.SI;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.alg.Partition;
import ch.alpine.tensor.qty.DateTime;

record RouteRecord(Scalar localDate, Scalar dist, Scalar up, Scalar dn, Tensor path) {
  static RouteRecord of(Tensor row) {
    Tensor path = Partition.of(row.extract(4, row.length()).maps(SI.DEGREES::equipWithUnit), 2);
    // date, km, up, dn, path coordinates
    return new RouteRecord( //
        row.Get(0), //
        row.Get(1), //
        row.Get(2), //
        row.Get(3), //
        path);
  }

  public String dateString() {
    return localDate.toString().substring(0, 10);
  }

  public Scalar updn() {
    return up.add(dn);
  }

  public String dateString(DateTimeFormatter dtf) {
    DateTime dateTime = (DateTime) localDate;
    return dateTime.format(dtf);
  }
}
