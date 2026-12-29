import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
import java.util.*;

/**
 * Read the original 1440x900, GUI 2/3, idle-driver test shots uiS-B-N.png
 * with a background-rate Geiger counter and B vanilla boss rows.
 * java tools/GaugePixels.java path/to/screenshots
 */
public class GaugePixels {
    static int first(BufferedImage pic,int x,int rgb,int height){
        int rows=0;
        for(int y=0;y<pic.getHeight();y++){
            rows=(pic.getRGB(x,y)&0xffffff)==rgb?rows+1:0;
            if(rows>=height)return y+1-rows;
        }
        return -1;
    }
    public static void main(String... args)throws Exception{
        int n=0,bad=0;
        for(Path p:Files.list(Path.of(args[0])).filter(x->x.getFileName().toString().startsWith("ui")&&x.toString().endsWith(".png")).sorted().toList()){
            String file=p.getFileName().toString();
            int scale=file.charAt(2)-48,rows=file.charAt(4)-48;
            int top=scale*(rows==0?6:22+19*(rows-1));
            BufferedImage pic=ImageIO.read(p.toFile());
            int meter=first(pic,6*scale,0x89e2ff,28*scale);
            int drive=first(pic,pic.getWidth()-167*scale,0xffc969,70*scale);
            boolean ok=meter==top&&drive==top;
            System.out.printf("%s %s expected %d meter %d dashboard %d%n",ok?"PASS":"FAIL",file,top,meter,drive);
            if(!ok)bad++;
            n++;
        }
        System.out.printf("TOTAL %d mismatch %d%n",n,bad);
        if(n!=10||bad!=0)System.exit(1);
    }
}
