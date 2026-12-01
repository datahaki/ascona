// code by jph
package ch.alpine.ascona.geo;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Container;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.JOptionPane;

import ch.alpine.bridge.awt.LazyMouse;
import ch.alpine.bridge.awt.LazyMouseListener;
import ch.alpine.bridge.awt.RenderQuality;
import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowOption;
import ch.alpine.bridge.fig.Showable;
import ch.alpine.bridge.fig.ShowableConfig;
import ch.alpine.bridge.fig.plt.ListLinePlot;
import ch.alpine.bridge.fig.plt.ListPlot;
import ch.alpine.bridge.fig.plt.StringPlot;
import ch.alpine.bridge.fig.plt.StringPlot.StringItem;
import ch.alpine.bridge.geo.GeoComponent;
import ch.alpine.bridge.geo.TilePixel;
import ch.alpine.bridge.geo.TileServers;
import ch.alpine.bridge.io.ResourceLocator;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.ref.util.ObjectProperties;
import ch.alpine.bridge.util.Fuse;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Drop;
import ch.alpine.tensor.col.ColorDataLists;
import ch.alpine.tensor.qty.DateTime;
import ch.alpine.tensor.red.Mean;
import ch.alpine.tensor.sca.Clip;
import ch.alpine.tensor.sca.Clips;

@ReflectionMarker
class MapCycling implements ManipulateProvider {
  public final TileServers tileServers = TileServers.OpenStreetMap;
  public Font font = new Font(Font.DIALOG, Font.BOLD, 12);
  public ColorDataLists cdl = ColorDataLists._097;
  public Color marker = Color.MAGENTA;
  public Color insert = Color.BLUE;
  public Integer width = 4;
  public final RouteParam routeParam = new RouteParam();
  public transient Fuse append = Fuse.init();
  // ---
  private static final String[] LEGEND = { "2023", "2024", "2026" };
  private static final Scalar[] MARKS = { //
      DateTime.of(2023, Month.JULY, 1, 0, 0), //
      DateTime.of(2024, Month.JULY, 1, 0, 0), //
      DateTime.of(2025, Month.JULY, 1, 0, 0), //
      DateTime.of(2027, Month.JULY, 1, 0, 0), //
  };
  final GeoComponent geoComponent = new GeoComponent() {
    @Override
    public void renderMore(Graphics2D graphics, ShowableConfig showableConfig) {
      RenderQuality.setQuality(graphics);
      RenderQuality.smoothLine(graphics, false);
      {
        Show show = new Show(cdl.cyclic());
        show.showOptions.flags.clear();
        if (origin().tile().z() < 10) {
          for (int i = 0; i < LEGEND.length; ++i) {
            final int fi = i;
            Clip clip = Clips.interval(MARKS[i], MARKS[i + 1]);
            segments.stream() //
                .filter(seg -> clip.isInside(seg.localDate())) //
                .map(seg -> seg.path()) //
                .forEach(path -> {
                  Showable showable = show.add(ListLinePlot.of(path));
                  showable.setStroke(new BasicStroke(width));
                  showable.setColor(cdl.cyclic().getColor(fi));
                });
          }
        } else {
          for (RouteRecord routeRecord : segments) {
            Showable showable = show.add(ListLinePlot.of(routeRecord.path()));
            showable.setStroke(new BasicStroke(width));
            showable.setColor(marker);
          }
          DateTimeFormatter dtf = DateTimeFormatter.ofPattern("uuuu MMM dd");
          for (int i = 0; i < LEGEND.length; ++i) {
            Clip clip = Clips.interval(MARKS[i], MARKS[i + 1]);
            List<StringItem> list = segments.stream() //
                .filter(seg -> clip.isInside(seg.localDate())) //
                .map(seg -> StringItem.of( //
                    Mean.of(seg.path()), //
                    font, //
                    seg.dateString(dtf) + " \u219d " + seg.updn())) //
                .toList();
            Showable showable = show.add(StringPlot.of(list));
            showable.setLabel(LEGEND[i]);
          }
          show.showOptions.flags.set(ShowOption.LEGEND, true);
        }
        show.showRender(graphics, showableConfig);
      }
      {
        Show show = new Show();
        show.showOptions.flags.clear();
        {
          Showable showable = show.add(ListLinePlot.of(geoPath.pathSeq));
          showable.setStroke(new BasicStroke(4f));
          showable.setColor(insert);
        }
        {
          show.add(ListPlot.of(geoPath.pathSeq));
        }
        show.showRender(graphics, showableConfig);
      }
    };
  };
  private final List<RouteRecord> segments = StaticHelper.segments();
  private final ResourceLocator resourceLocator = ResourceLocator.of(MapCycling.class);
  private final Path properties = resourceLocator.properties(MapParam.class);
  private final Path path = resourceLocator.resolve("francetours.properties");
  private final MapParam mapParam = ObjectProperties.tryLoad(new MapParam(), properties);
  private final GeoPath geoPath = new GeoPath();

  public MapCycling() {
    geoComponent.setTilePixel(mapParam.prod());
    ObjectProperties.tryLoad(geoPath, path);
    LazyMouseListener lml = new LazyMouseListener() {
      @Override
      public void lazyClicked(MouseEvent mouseEvent) {
        TilePixel tilePixel = geoComponent.fromPoint(mouseEvent.getPoint());
        int button = mouseEvent.getButton();
        switch (button) {
        case 1:
          geoPath.pathSeq.append(tilePixel.lon_lat());
          geoComponent.repaint();
          break;
        case 3:
          if (0 < geoPath.pathSeq.length()) {
            geoPath.pathSeq = Drop.TAIL.of(geoPath.pathSeq, 1);
            geoComponent.repaint();
          }
          break;
        }
      }
    };
    new LazyMouse(lml).addListenersTo(geoComponent);
  }

  @Override
  public Container getContainer() {
    geoComponent.tileServer = tileServers;
    if (append.getAndClear()) {
      if (1 < geoPath.pathSeq.length()) {
        String line = routeParam.line(geoPath.pathSeq);
        IO.println(line);
        Path user_dir = Path.of(System.getProperty("user.dir"));
        Path path = user_dir.resolve("src/main/resources/ch/alpine/ascona/geo/2024_routes.csv");
        path.toAbsolutePath().normalize();
        try {
          Files.writeString(path, line + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
          throw new UncheckedIOException(e);
        }
        segments.add(routeParam.rec(geoPath.pathSeq));
        geoPath.pathSeq = Tensors.empty();
      } else {
        JOptionPane.showMessageDialog(geoComponent, "path too short");
      }
    }
    return geoComponent;
  }

  @Override
  public void windowClosed() {
    ObjectProperties.trySave(geoPath, path);
    geoComponent.tileServer.cache().clearQueue();
    mapParam.read(geoComponent.getTilePixel());
    ObjectProperties.trySave(mapParam, properties);
  }

  static void main() {
    new MapCycling().runStandalone();
  }
}
