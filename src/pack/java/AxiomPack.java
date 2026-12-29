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
    static final BufferedImage sheet=new BufferedImage(1400,1040,BufferedImage.TYPE_INT_RGB);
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
    static void regalia(Path root)throws Exception{
        String[] keys={"spire","mantle","seal","splinter"};
        String[] labels={"CROWN  /  ×7","PAULDRON  /  ×2","CHEST SEAL","SPLINTER  /  ×2"};
        g.setColor(new Color(colors[3]));g.setFont(new Font("SansSerif",Font.BOLD,21));
        g.drawString("T H E   A B S O L U T E   F O R M     /     I N T A C T    +    F R A C T U R E D",32,650);
        for(int i=0;i<4;i++){
            int left=12+i*345;
            g.setColor(new Color(0x111324));g.fillRect(left,680,336,340);
            g.setColor(new Color(0xe7e6f9));g.setFont(new Font("SansSerif",Font.BOLD,15));
            g.drawString(labels[i],left+18,712);
            for(int f=0;f<2;f++){
                boolean broken=f>0;
                int trim=broken?2:3,light=broken?7:5;
                parts.clear();
                switch(i){
                    case 0 -> {
                        add(0,6,3.5,.65,1.1,trim);
                        add(0,6.65,2.4,1.7,1.05,0);
                        add(0,6.8,1,1.25,1.3,light);
                        for(int sign:new int[]{-1,1}){
                            add(sign*1.42,6.7,.44,1.5,.9,trim);
                            add(sign*1.75,7.95,.32,.9,.8,light);
                        }
                        add(0,8.35,1.55,1.05,.95,trim);
                        add(broken?.45:0,broken?10:9.4,.8,1.35,.7,light);
                        add(0,5.25,.85,.75,.8,trim);
                    }
                    case 1 -> {
                        for(int k=0;k<3;k++){
                            double x=broken&&k==1?.65:0,y=5+k*1.65;
                            add(x,y,4.6+k*.85,1.55,5.6+k*.6,0);
                            add(x,y,4.7+k*.85,.35,5.7+k*.6,trim);
                            add(x,y+.35,1,1.2,5.8+k*.6,4);
                        }
                        add(0,9.85,4.25,.65,5.25,trim);
                        add(broken?-.55:0,broken?11:10.5,2.6,.6,3.35,light);
                    }
                    case 2 -> {
                        for(int sign:new int[]{-1,1})for(int j=0;j<3;j++){
                            double offset=broken&&sign==1?.65:0;
                            add(sign*(1.25+j*.71),7.25+j*.87+offset,.85,1.28,.65,trim);
                            add(sign*(1.15+j*.55),6.25+j*.7,.6,.7,.65,4);
                        }
                        add(0,5,1,5,.8,0);add(0,6.85,2.05,2.05,1,trim);
                        add(0,7.2,1.35,1.35,1.2,light);add(0,broken?3.6:4.3,.58,.8,.9,light);
                    }
                    default -> {
                        add(0,6,1.25,4,.85,0);add(0,6.6,.5,3.4,1,light);
                        add(0,10,1.8,.55,1.05,trim);
                        add(broken?.55:0,broken?4.1:5,.65,1,.85,trim);
                    }
                }
                write(root,keys[i]+(broken?"_fractured":""));
                parts.sort(Comparator.comparingDouble(Part::depth));
                int cx=left+84+f*168;
                for(Part part:parts){
                    g.setColor(new Color(colors[part.material]));
                    g.fillRect(cx+(int)Math.round((part.x-part.w/2)*20),
                        855+(int)Math.round((8-part.y-part.h)*20),(int)Math.ceil(part.w*20),(int)Math.ceil(part.h*20));
                }
                g.setColor(new Color(0xabbace));g.setFont(new Font("SansSerif",Font.PLAIN,14));
                String label=broken?"FRACTURED":"INTACT";
                g.drawString(label,cx-g.getFontMetrics().stringWidth(label)/2,992);
            }
        }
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
        g.setColor(new Color(0x080a13));g.fillRect(0,0,1400,1040);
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
        regalia(root);
        // A suspended cyan core inside two mirrored, stepped gold ribs.
        parts.clear();
        add(0,5,5,6,4,4);
        add(0,6,3,4,4.4,5);
        add(0,7,1,2,4.8,7);
        for(int sign:new int[]{-1,1}){
            for(int j=0;j<5;j++){
                add(sign*(j+.5),1.5+j,1.1,1.2,2,3);
                add(sign*(j+.5),2.6+j,.95,.75,1.6,0);
            }
            add(sign*5,6.5,1,4,2,3);
            add(sign*4.5,10.5,1.8,1,2,3);
            add(sign*3,11.5,2,1,2,3);
            add(sign*1.5,11,1,.9,2,3);
            add(sign*3,8,.6,2,2,5);
        }
        add(0,12.7,1.3,1.3,1.3,7);
        write(root,"heart_of_creation");
        g.dispose();ImageIO.write(sheet,"png",Path.of(args[1]).toFile());
    }
}
