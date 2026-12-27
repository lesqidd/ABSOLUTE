import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;

public final class AxiomPack {
    static final String[] states={"dormant","resonating","awakened","fragmented","unstable","absolute","broken"};
    static final String[] names={"night","steel","silver","gold","violet","light","red","white"};
    static final int[] colors={0x161729,0x45475f,0xabbace,0xe2ae5e,0x8052cf,0x69efff,0xff385e,0xfffaf1};
    static final String[] faces={"north","south","east","west","up","down"};
    static final StringJoiner textures=new StringJoiner(",");
    static final BufferedImage sheet=new BufferedImage(1400,604,BufferedImage.TYPE_INT_RGB);
    static final Graphics2D g=sheet.createGraphics();
    static final String display="""
        "display":{
        "gui":{"rotation":[0,0,-40],"translation":[-1,-1,0],"scale":[0.68,0.68,0.68]},
        "firstperson_righthand":{"rotation":[0,-90,22],"translation":[1,1,-2],"scale":[0.65,0.65,0.65]},
        "firstperson_lefthand":{"rotation":[0,90,-22],"translation":[1,1,-2],"scale":[0.65,0.65,0.65]},
        "thirdperson_righthand":{"rotation":[0,-90,46],"translation":[0,3,1],"scale":[0.85,0.85,0.85]},
        "thirdperson_lefthand":{"rotation":[0,90,-46],"translation":[0,3,1],"scale":[0.85,0.85,0.85]},
        "ground":{"scale":[0.45,0.45,0.45]}}
        """;
    record Part(double x,double y,double w,double h,double depth,int material){
        String json(){
            StringJoiner sides=new StringJoiner(",");
            for(String f:faces)sides.add("\""+f+"\":{\"texture\":\"#"+names[material]+"\",\"uv\":[0,0,16,16]}");
            return "{\"from\":["+(8+x-w/2)+","+y+","+(8-depth/2)+"],\"to\":["+(8+x+w/2)+","+(y+h)+","+(8+depth/2)+"],\"faces\":{"+sides+"}}";
        }
    }
    static final ArrayList<Part> parts=new ArrayList<>();
    static void add(double x,double y,double w,double h,double depth,int mat){parts.add(new Part(x,y,w,h,depth,mat));}
    static void blade(int s){
        parts.clear();
        boolean regal=s>=2, split=s==3, unstable=s==4;
        int core=s==0?1:unstable?6:s==5?7:s==6?1:5;
        int trim=regal?3:1;
        add(0,-3,1,5,1,0);
        for(int i=0;i<4;i++)add(0,-2+i,1.15,.25,1.15,1);
        add(0,-3.5,1.6,.9,1.6,trim);
        add(0,-3.8,.8,.55,.8,core);
        add(0,1.5,regal?7:5,.7,1.3,trim);
        for(int sign:new int[]{-1,1})if(regal){
            for(int i=0;i<3;i++){
                add(sign*(2.7+.55*i),1.85+i*.65,.75,.85,1.15,3);
                add(sign*(2.4-.6*i),1.25-i*.48,.7,.6,1.05,3);
            }
            add(sign*3.9,4,.45,1.1,.65,core);
        }
        for(int i=0;i<7;i++){
            if(s==6&&i>=4)break;
            double dx=split?((i%2==0?1:-1)*(i+1)*.35):unstable&&i%2==1?.42:0;
            double y=2.25+i*(split?2.75:2.4);
            double width=(regal?2.8:2.15)*(i==6?.38:i==5?.72:1);
            double height=split?2.05:unstable?2.24:2.4;
            add(dx,y,width,height,.75,s==5?7:2);
            add(dx,y,width*.65,height,.86,regal?0:1);
            add(dx,y,width*(s==1?.09:.19),height,1,core);
            if(s!=0 && s!=6 && i<6){
                int dir=(i%2==0?1:-1);
                for(int j=1;j<=3;j++)add(dx+dir*j*width*.105,y+.3+j*.28,.28,.38,1.06,core);
            }
        }
        if(s==6){
            add(-.94,11.85,.92,.65,.75,2);
            add(-1.15,12.5,.5,.55,.75,2);
            add(.7,11.85,1.4,.32,.72,1);
            add(.94,12.17,.92,.37,.75,2);
        }else{
            double tip=split?2.25+6*2.75+2.05:unstable?18.89:19.05;
            double offset=split?2.45:0;
            add(offset,tip,.59,.65,.63,s==5?7:2);
            add(offset,tip+.65,.25,.4,.42,core);
        }
        add(0,1,2.35,2.35,1.65,trim);
        add(0,1.3,1.8,1.75,1.75,0);
        add(0,1.6,1.1,1.15,1.9,core);
    }
    static void write(Path root,String key)throws Exception{
        StringJoiner elements=new StringJoiner(",");
        for(Part part:parts)elements.add(part.json());
        Files.writeString(root.resolve("models/item/"+key+".json"),"{"+display+",\"textures\":{\"particle\":\"#steel\","+textures+"},\"elements\":["+elements+"]}");
        Files.writeString(root.resolve("items/"+key+".json"),"{\"model\":{\"type\":\"minecraft:model\",\"model\":\"absolute:item/"+key+"\"}}");
    }
    public static void main(String[] args)throws Exception{
        Path root=Path.of(args[0],"assets/absolute");
        for(String dir:new String[]{"items","models/item","textures/item"})Files.createDirectories(root.resolve(dir));
        Random rng=new Random(77);
        for(int i=0;i<names.length;i++){
            textures.add("\""+names[i]+"\":\"absolute:item/"+names[i]+"\"");
            BufferedImage texture=new BufferedImage(16,16,BufferedImage.TYPE_INT_RGB);
            for(int x=0;x<16;x++)for(int y=0;y<16;y++){
                Color c=new Color(colors[i]);int d=rng.nextInt(9)-4+(x<3?8:x>12?-8:0);
                texture.setRGB(x,y,new Color(Math.clamp(c.getRed()+d,0,255),Math.clamp(c.getGreen()+d,0,255),Math.clamp(c.getBlue()+d,0,255)).getRGB());
            }
            ImageIO.write(texture,"png",root.resolve("textures/item/"+names[i]+".png").toFile());
        }
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(new Color(0x080a13));g.fillRect(0,0,1400,604);
        g.setColor(new Color(0xe2ae5e));g.setFont(new Font("SansSerif",Font.BOLD,21));
        g.drawString("A X I O M    /    S E V E N   S T A T E S",32,46);
        for(int i=0;i<7;i++){
            blade(i);write(root,"axiom_"+states[i]);
            g.setColor(new Color(0x111324));g.fillRect(12+198*i,76,188,504);
            int cx=106+198*i;
            parts.sort(Comparator.comparingDouble(Part::depth));
            for(Part p:parts){
                g.setColor(new Color(colors[p.material]));
                g.fillRect(cx+(int)Math.round(16*(p.x-p.w/2)),440-(int)Math.round(16*(p.y+p.h)),(int)Math.ceil(16*p.w),(int)Math.ceil(16*p.h));
            }
            g.setColor(new Color(0xe7e6f9));g.setFont(new Font("SansSerif",Font.BOLD,15));
            String label=states[i].toUpperCase(Locale.ROOT);
            g.drawString(label,cx-g.getFontMetrics().stringWidth(label)/2,553);
        }
        g.dispose();ImageIO.write(sheet,"png",Path.of(args[1]).toFile());
    }
}
