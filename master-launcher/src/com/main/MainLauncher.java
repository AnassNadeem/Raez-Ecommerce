package com.main;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.io.File;
import java.net.URISyntaxException;
import java.util.Scanner;
import java.util.Random;

public class MainLauncher {

    private static final Color BG_BASE    = new Color(6, 8, 18);
    private static final Color BORDER_DIM = new Color(255, 255, 255, 48);

    // Resolved once at startup — the folder that contains all module folders.
    // Works for everyone regardless of where they cloned the repo.
    private static final String ROOT = resolveProjectRoot();

    private static String resolveProjectRoot() {
        try {
            File classFile = new File(
                MainLauncher.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            // classes → target → master-launcher → Raez-Ecommerce-main (ROOT)
            File root = classFile
                .getParentFile()  // classes
                .getParentFile()  // target
                .getParentFile(); // master-launcher's parent = ROOT
            System.out.println("Detected project root: " + root.getAbsolutePath());
            return root.getAbsolutePath();
        } catch (URISyntaxException e) {
            return new File(System.getProperty("user.dir")).getParent();
        }
    }

    // Shorthand to build an absolute path from the project root + a subfolder name.
    private static String path(String... parts) {
        StringBuilder sb = new StringBuilder(ROOT);
        for (String part : parts)
            sb.append(File.separator).append(part);
        return sb.toString();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainLauncher::createAndShowGUI);
    }

    private static void createAndShowGUI() {
        JFrame frame = new JFrame("RAEZ — Control Panel");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(980, 560);
        frame.setResizable(false);
        frame.setUndecorated(true);
        frame.setLocationRelativeTo(null);

        AnimatedBackgroundPanel root = new AnimatedBackgroundPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(BorderFactory.createEmptyBorder(38, 60, 38, 60));

        ShuffleTitle title = new ShuffleTitle();
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Ecommerce Platform");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(125, 138, 168));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        GradientDivider divider = new GradientDivider();
        divider.setAlignmentX(Component.CENTER_ALIGNMENT);

        root.add(title);
        root.add(Box.createRigidArea(new Dimension(0, 5)));
        root.add(subtitle);
        root.add(Box.createRigidArea(new Dimension(0, 22)));
        root.add(divider);
        root.add(Box.createRigidArea(new Dimension(0, 32)));

        // All paths are now built dynamically from ROOT so they work on any machine.
        // The folder names here must match the actual folder names in the repo.
        Object[][] topApps = {
        	    {"Products",  path("raez"),                   "com.reaz.model.MainApp",              "javafx"},
        	    {"Customers", path("raez-marketplace"),        "com.raez.raez_marketplace.Main",      "javafx"},
        	    {"Orders",    path("raez-order-management"),   "Main",                                "javafx"},
        	    {"Delivery",  path("MyApp"),                   "application.Main",                    "javafx"}
        	};
        Object[][] bottomApps = {
        	    {"Warehouse", path("Ecommerce1"),              "Ecommerce1.Ecommerce1.Warehouse_App", "javafx"},
        	    {"Reviews",   path("raez-reviews"),            "com.raez.reviews.app.ReviewsApplication", "javafx"},
        	    {"Finance",   path("finance-reporting-app"),   "com.raez.finance.MainApp",            "exec"}
        	};
        JPanel topRow = new JPanel(new GridLayout(1, 4, 16, 0));
        topRow.setOpaque(false);
        topRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        topRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        int idx = 0;
        for (Object[] a : topApps)
            topRow.add(new GlassButton((String)a[0], (String)a[1], (String)a[2], (String)a[3], idx++));

        JPanel botRow = new JPanel(new GridLayout(1, 3, 16, 0));
        botRow.setOpaque(false);
        botRow.setPreferredSize(new Dimension(648, 100));
        botRow.setMaximumSize(new Dimension(648, 100));
        for (Object[] a : bottomApps)
            botRow.add(new GlassButton((String)a[0], (String)a[1], (String)a[2], (String)a[3], idx++));

        JPanel botWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        botWrapper.setOpaque(false);
        botWrapper.setAlignmentX(Component.CENTER_ALIGNMENT);
        botWrapper.add(botRow);

        root.add(topRow);
        root.add(Box.createRigidArea(new Dimension(0, 16)));
        root.add(botWrapper);

        frame.setContentPane(root);
        frame.setOpacity(0f);
        frame.setVisible(true);

        Timer fadeIn = new Timer(16, null);
        float[] opacity = {0f};
        fadeIn.addActionListener(e -> {
            opacity[0] = Math.min(1f, opacity[0] + 0.035f);
            frame.setOpacity(opacity[0]);
            if (opacity[0] >= 1f) ((Timer)e.getSource()).stop();
        });
        fadeIn.start();
    }

    // ── Title: shows ZEAR, waits, then slowly shuffles into RAEZ ──
    static class ShuffleTitle extends JComponent {

        private static final Font   FNT    = new Font("Segoe UI", Font.BOLD, 64);
        private static final char[] TARGET = {'R','A','E','Z'};
        private static final char[] START  = {'Z','E','A','R'};

        private final float[] cx   = new float[4];
        private final float[] tx   = new float[4];
        private final float[] arcY = {0f, 0f, 0f, 0f};
        private final char[]  ch   = {'Z','E','A','R'};

        private boolean animDone = false;
        private boolean holdDone = false;
        private float   glowPulse = 0f;

        ShuffleTitle() {
            setOpaque(false);
            setPreferredSize(new Dimension(520, 84));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));

            Timer delay = new Timer(1500, e -> startShuffle());
            delay.setRepeats(false);
            delay.start();

            Timer initDraw = new Timer(80, e -> repaint());
            initDraw.setRepeats(false);
            initDraw.start();

            new Timer(16, e -> {
                if (animDone) {
                    glowPulse = (float)(Math.sin(System.currentTimeMillis() / 900.0) * 0.5 + 0.5);
                    repaint();
                }
            }).start();
        }

        private void startShuffle() {
            holdDone = true;

            FontMetrics fm = getFontMetrics(FNT);
            int letterW = fm.charWidth('R');
            int spacing = 10;
            int totalW  = 4 * letterW + 3 * spacing;
            int startX  = (getWidth() - totalW) / 2;

            for (int i = 0; i < 4; i++) {
                ch[i] = START[i];
                cx[i] = startX + i * (letterW + spacing);
            }

            int[] targetIdx = {3, 1, 2, 0};
            for (int i = 0; i < 4; i++)
                tx[i] = startX + targetIdx[i] * (letterW + spacing);

            long startTime = System.currentTimeMillis();
            long duration  = 2800;

            Timer anim = new Timer(16, null);
            anim.addActionListener(e -> {
                long elapsed = System.currentTimeMillis() - startTime;
                float t = Math.min(1f, (float)elapsed / duration);

                for (int i = 0; i < 4; i++)
                    cx[i] += (tx[i] - cx[i]) * 0.03f;

                float arc = (float)Math.sin(t * Math.PI);
                arcY[1] = -arc * 36f;
                arcY[2] =  arc * 36f;

                repaint();

                if (t >= 1f) {
                    anim.stop();
                    animDone = true;
                    for (int i = 0; i < 4; i++) ch[i] = TARGET[i];
                }
            });
            anim.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
            g2.setFont(FNT);

            FontMetrics fm = g2.getFontMetrics();
            int letterW = fm.charWidth('R');
            int spacing = 10;
            int totalW  = 4 * letterW + 3 * spacing;
            int baseX   = (getWidth() - totalW) / 2;
            int ty      = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;

            if (!holdDone) {
                for (int i = 0; i < 4; i++) {
                    Color c = lerpColor(new Color(192, 158, 255), new Color(75, 192, 255), (float)i / 3);
                    int lx = baseX + i * (letterW + spacing);
                    g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 55));
                    g2.drawString(String.valueOf(START[i]), lx + 2, ty + 3);
                    g2.setColor(c);
                    g2.drawString(String.valueOf(START[i]), lx, ty);
                }
            } else if (!animDone) {
                for (int i = 0; i < 4; i++) {
                    Color c = lerpColor(new Color(192, 158, 255), new Color(75, 192, 255), (float)i / 3);
                    int yOff = (int)arcY[i];
                    g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 55));
                    g2.drawString(String.valueOf(ch[i]), (int)cx[i] + 2, ty + 3 + yOff);
                    g2.setColor(c);
                    g2.drawString(String.valueOf(ch[i]), (int)cx[i], ty + yOff);
                }
            } else {
                int ga = (int)(28 + glowPulse * 55);
                for (int i = 0; i < 4; i++) {
                    Color c = lerpColor(new Color(192, 158, 255), new Color(75, 192, 255), (float)i / 3);
                    int lx = baseX + i * (letterW + spacing);
                    g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), ga));
                    g2.drawString(String.valueOf(TARGET[i]), lx + 2, ty + 3);
                    g2.drawString(String.valueOf(TARGET[i]), lx - 1, ty - 1);
                    g2.setPaint(new GradientPaint(lx, 0, new Color(192, 158, 255), lx + letterW, 0, new Color(75, 192, 255)));
                    g2.drawString(String.valueOf(TARGET[i]), lx, ty);
                }
            }
            g2.dispose();
        }

        private Color lerpColor(Color a, Color b, float t) {
            return new Color(
                (int)(a.getRed()   + (b.getRed()   - a.getRed())   * t),
                (int)(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int)(a.getBlue()  + (b.getBlue()  - a.getBlue())  * t));
        }
    }

    // ── Background: drifting orbs + rising particles + vignette ──
    static class AnimatedBackgroundPanel extends JPanel {

        private static final int ORBS = 6, PARTICLES = 70;

        private final float[] ox=new float[ORBS], oy=new float[ORBS];
        private final float[] odx=new float[ORBS],ody=new float[ORBS];
        private final float[] orad=new float[ORBS],oalp=new float[ORBS];
        private final Color[] ocol=new Color[ORBS];
        private final float[] px=new float[PARTICLES],py=new float[PARTICLES];
        private final float[] pdy=new float[PARTICLES],palp=new float[PARTICLES];
        private final float[] prad=new float[PARTICLES];

        AnimatedBackgroundPanel() {
            setBackground(BG_BASE); setOpaque(true);
            Color[] palette = {
                new Color(100,48,215),new Color(42,118,228),
                new Color(28,172,198),new Color(138,52,208),
                new Color(52,84,242), new Color(88,32,178)
            };
            Random rng=new Random(13);
            for(int i=0;i<ORBS;i++){
                ox[i]=60+rng.nextFloat()*860; oy[i]=40+rng.nextFloat()*480;
                odx[i]=(rng.nextFloat()-.5f)*.40f; ody[i]=(rng.nextFloat()-.5f)*.32f;
                orad[i]=150+rng.nextFloat()*140; oalp[i]=.05f+rng.nextFloat()*.05f;
                ocol[i]=palette[i];
            }
            Random prng=new Random(42);
            for(int i=0;i<PARTICLES;i++){
                px[i]=prng.nextFloat()*980; py[i]=prng.nextFloat()*560;
                pdy[i]=.08f+prng.nextFloat()*.28f; palp[i]=.15f+prng.nextFloat()*.45f;
                prad[i]=.8f+prng.nextFloat()*2f;
            }
            new Timer(16,e->{
                int W=Math.max(getWidth(),980),H=Math.max(getHeight(),560);
                for(int i=0;i<ORBS;i++){
                    ox[i]+=odx[i];oy[i]+=ody[i];
                    if(ox[i]<-orad[i]||ox[i]>W+orad[i])odx[i]*=-1;
                    if(oy[i]<-orad[i]||oy[i]>H+orad[i])ody[i]*=-1;
                }
                for(int i=0;i<PARTICLES;i++){py[i]-=pdy[i];if(py[i]<-5)py[i]=H+5;}
                repaint();
            }).start();
        }

        @Override protected void paintComponent(Graphics g){
            super.paintComponent(g);
            int W=getWidth(),H=getHeight();
            Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING,RenderingHints.VALUE_RENDER_QUALITY);
            g2.setPaint(new GradientPaint(0,0,new Color(6,8,18),W,H,new Color(10,14,30)));
            g2.fillRect(0,0,W,H);
            for(int i=0;i<ORBS;i++){
                float r=orad[i];int a=Math.min(255,Math.max(0,(int)(oalp[i]*255)));Color c=ocol[i];
                g2.setPaint(new RadialGradientPaint(ox[i],oy[i],r,new float[]{0f,1f},
                    new Color[]{new Color(c.getRed(),c.getGreen(),c.getBlue(),a),
                                new Color(c.getRed(),c.getGreen(),c.getBlue(),0)}));
                g2.fillOval((int)(ox[i]-r),(int)(oy[i]-r),(int)(2*r),(int)(2*r));
            }
            for(int i=0;i<PARTICLES;i++){
                int a=(int)(palp[i]*170);g2.setColor(new Color(185,165,255,a));
                float r=prad[i];g2.fill(new Ellipse2D.Float(px[i]-r,py[i]-r,2*r,2*r));
            }
            g2.setColor(new Color(255,255,255,3));
            for(int gx=0;gx<W;gx+=44)g2.drawLine(gx,0,gx,H);
            for(int gy=0;gy<H;gy+=44)g2.drawLine(0,gy,W,gy);
            g2.setPaint(new RadialGradientPaint(W*.5f,H*.5f,(float)Math.max(W,H)*.68f,
                new float[]{0f,1f},new Color[]{new Color(0,0,0,0),new Color(0,0,0,145)}));
            g2.fillRect(0,0,W,H);g2.dispose();
        }
    }

    static class GradientDivider extends JComponent {
        GradientDivider(){setOpaque(false);setPreferredSize(new Dimension(500,2));setMaximumSize(new Dimension(500,2));}
        @Override protected void paintComponent(Graphics g){
            Graphics2D g2=(Graphics2D)g.create();
            g2.setPaint(new LinearGradientPaint(0,0,getWidth(),0,new float[]{0f,.5f,1f},
                new Color[]{new Color(0,0,0,0),new Color(155,115,255,190),new Color(0,0,0,0)}));
            g2.fillRect(0,0,getWidth(),getHeight());g2.dispose();
        }
    }

    // ── Module card ──
    static class GlassButton extends JComponent {

        private static final Color[] ACCENTS = {
            new Color(138,100,255),new Color(55,165,255),new Color(42,205,175),
            new Color(175,100,228),new Color(72,148,255),new Color(92,212,182),
            new Color(205,108,255)
        };
        private static final int PRODUCTS=0,CUSTOMERS=1,ORDERS=2,DELIVERY=3,
                                  WAREHOUSE=4,REVIEWS=5,FINANCE=6;

        private final String label,dir,mainClass,launchType;
        private final Color  accent;
        private final int    moduleIndex;
        private float   hoverT=0f,fadeT=0f,clickFlash=0f;
        private boolean inside=false,pressed=false;
        private final Timer hoverAnim;

        GlassButton(String label,String dir,String mainClass,String launchType,int index){
            this.label=label;this.dir=dir;this.mainClass=mainClass;
            this.launchType=launchType;this.moduleIndex=index;
            this.accent=ACCENTS[index%ACCENTS.length];
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(190,100));

            Timer fd=new Timer(300+index*80,e->startFadeIn());
            fd.setRepeats(false);fd.start();

            hoverAnim=new Timer(12,e->{
                hoverT=inside?Math.min(1f,hoverT+.08f):Math.max(0f,hoverT-.08f);
                if(clickFlash>0)clickFlash=Math.max(0f,clickFlash-.07f);
                repaint();
                if(hoverT<=0f||hoverT>=1f)((Timer)e.getSource()).stop();
            });

            addMouseListener(new MouseAdapter(){
                @Override public void mouseEntered(MouseEvent e){inside=true;hoverAnim.restart();}
                @Override public void mouseExited (MouseEvent e){inside=false;hoverAnim.restart();}
                @Override public void mousePressed(MouseEvent e){pressed=true;repaint();}
                @Override public void mouseReleased(MouseEvent e){pressed=false;repaint();}
                @Override public void mouseClicked(MouseEvent e){
                    clickFlash=1f;hoverAnim.restart();
                    launchMavenProject(dir,mainClass,launchType);
                }
            });
        }

        private void startFadeIn(){
            Timer ft=new Timer(16,null);
            ft.addActionListener(e->{
                fadeT=Math.min(1f,fadeT+.06f);repaint();
                if(fadeT>=1f)((Timer)e.getSource()).stop();
            });ft.start();
        }

        @Override protected void paintComponent(Graphics g){
            if(fadeT<=0f)return;
            int W=getWidth(),H=getHeight();
            float t=hoverT,fade=fadeT;
            int yOff=pressed?1:0,yDrift=(int)((1f-fade)*18),arc=18;

            Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,fade));
            g2.translate(0,yDrift);

            if(clickFlash>0){g2.setColor(new Color(255,255,255,(int)(clickFlash*55)));g2.fillRoundRect(0,yOff,W,H-yOff,arc,arc);}
            g2.setColor(new Color(255,255,255,(int)(22+t*32)));g2.fillRoundRect(0,yOff,W,H-yOff,arc,arc);
            g2.setColor(new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),(int)(t*40)));g2.fillRoundRect(0,yOff,W,H-yOff,arc,arc);
            g2.setPaint(new LinearGradientPaint(0,yOff,0,yOff+H*.42f,new float[]{0f,1f},
                new Color[]{new Color(255,255,255,(int)(65+t*55)),new Color(255,255,255,0)}));
            g2.fillRoundRect(0,yOff,W,(int)(H*.52),arc,arc);
            g2.setPaint(new LinearGradientPaint(0,H-14,0,H,new float[]{0f,1f},
                new Color[]{new Color(0,0,0,0),new Color(0,0,0,35)}));
            g2.fillRoundRect(0,yOff,W,H-yOff,arc,arc);

            g2.setStroke(new BasicStroke(1.5f));
            g2.setColor(new Color(lerp(BORDER_DIM.getRed(),accent.getRed(),t),
                lerp(BORDER_DIM.getGreen(),accent.getGreen(),t),
                lerp(BORDER_DIM.getBlue(),accent.getBlue(),t),(int)(60+t*155)));
            g2.drawRoundRect(0,yOff,W-1,H-1-yOff,arc,arc);

            if(t>0.02f){
                Composite prev=g2.getComposite();
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,fade*t*.22f));
                g2.setColor(accent);g2.setStroke(new BasicStroke(4.5f));
                g2.drawRoundRect(-2,yOff-2,W+3,H+3-yOff,arc+3,arc+3);
                g2.setComposite(prev);
            }

            int lw=(int)(24+t*32),lx1=(W-lw)/2,lx2=lx1+lw,ly=H-7+yOff;
            g2.setPaint(new LinearGradientPaint(lx1,ly,lx2,ly,new float[]{0f,.5f,1f},
                new Color[]{new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),0),
                    new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),(int)(45+t*190)),
                    new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),0)}));
            g2.setStroke(new BasicStroke(2f));g2.drawLine(lx1,ly,lx2,ly);

            drawIcon(g2,14,yOff+12,16,accent,t);

            Font labelFont=new Font("Segoe UI",Font.BOLD,13);
            g2.setFont(labelFont);FontMetrics fm=g2.getFontMetrics();
            int tx=(W-fm.stringWidth(label))/2,ty=(int)(H*.62)+fm.getAscent()/2+yOff;
            if(t>0.02f){g2.setColor(new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),(int)(t*90)));g2.drawString(label,tx+1,ty+1);}
            int lum=(int)(215+t*40);
            g2.setColor(new Color(lum,lum,Math.min(255,lum+12)));g2.drawString(label,tx,ty);

            if(t>0.05f){
                Font hf=new Font("Segoe UI",Font.PLAIN,10);g2.setFont(hf);
                FontMetrics hfm=g2.getFontMetrics();String hint="Launch →";
                int hx=(W-hfm.stringWidth(hint))/2,hy=ty+hfm.getAscent()+3;
                g2.setColor(new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),(int)(t*160)));
                g2.drawString(hint,hx,hy);
            }
            g2.dispose();
        }

        private void drawIcon(Graphics2D g2,int x,int y,int size,Color accent,float t){
            int alpha=(int)(120+t*100);
            g2.setColor(new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),alpha));
            g2.setStroke(new BasicStroke(1.6f));int s=size;
            switch(moduleIndex){
                case PRODUCTS:g2.drawRect(x,y+3,s-4,s-4);g2.drawLine(x,y+6,x+s-4,y+6);g2.drawLine(x+(s-4)/2,y+3,x+(s-4)/2,y+6);break;
                case CUSTOMERS:g2.drawOval(x+3,y,s-6,s/2-1);g2.drawArc(x,y+s/2,s-1,s/2,0,180);break;
                case ORDERS:g2.drawRoundRect(x+1,y+2,s-3,s-3,3,3);g2.drawLine(x+4,y+6,x+s-4,y+6);g2.drawLine(x+4,y+9,x+s-4,y+9);g2.drawLine(x+4,y+12,x+s-7,y+12);break;
                case DELIVERY:g2.drawRect(x,y+4,s-6,s-7);g2.drawRect(x+s-5,y+6,4,s-9);g2.drawOval(x+1,y+s-5,4,4);g2.drawOval(x+s-5,y+s-5,4,4);break;
                case WAREHOUSE:g2.drawRect(x+1,y+5,s-3,s-6);g2.drawLine(x,y+5,x+s/2,y+1);g2.drawLine(x+s/2,y+1,x+s-1,y+5);g2.drawRect(x+(s-5)/2,y+9,5,s-6);break;
                case REVIEWS:int[]sx={x+s/2,x+s/2+3,x+s-1,x+s/2+4,x+s-1,x+s/2,x+1,x+s/2-4,x+1,x+s/2-3};int[]sy={y,y+3,y+3,y+6,y+s-1,y+s-4,y+s-1,y+6,y+3,y+3};g2.drawPolygon(sx,sy,10);break;
                case FINANCE:g2.drawLine(x+2,y+s-2,x+2,y+8);g2.drawRect(x+1,y+8,3,s-10);g2.drawRect(x+6,y+5,3,s-7);g2.drawRect(x+11,y+2,3,s-4);break;
                default:g2.fillOval(x+s/2-3,y+s/2-3,6,6);
            }
        }

        private static int lerp(int a,int b,float t){return Math.min(255,Math.max(0,(int)(a+(b-a)*t)));}
    }

    // ── Launches the module in a background thread ──
    private static void launchMavenProject(String projectDir,String mainClass,String launchType){
        new Thread(()->{
            try{
                // Print resolved path so the team can debug if needed
                System.out.println("Launching module at: " + projectDir);
                File dir=new File(projectDir);
                if(!dir.exists()){
                    SwingUtilities.invokeLater(()->JOptionPane.showMessageDialog(null,
                        "Could not find module folder:\n"+projectDir+
                        "\n\nMake sure all modules are in the same root folder as master-launcher.",
                        "Folder Not Found",JOptionPane.ERROR_MESSAGE));
                    return;
                }
                ProcessBuilder pb;
                if(System.getProperty("os.name").toLowerCase().contains("win")){
                    if("javafx".equals(launchType))
                        pb=new ProcessBuilder("mvn.cmd","clean","compile","javafx:run");
                    else
                        pb=new ProcessBuilder("mvn.cmd","clean","compile","exec:java","-Dexec.mainClass="+mainClass);
                }else{
                    if("javafx".equals(launchType))
                        pb=new ProcessBuilder("bash","-c","mvn clean compile javafx:run");
                    else
                        pb=new ProcessBuilder("bash","-c","mvn clean compile exec:java -Dexec.mainClass="+mainClass);
                }
                pb.directory(dir);
                pb.redirectOutput(ProcessBuilder.Redirect.INHERIT);
                pb.redirectError(ProcessBuilder.Redirect.INHERIT);
                Process process=pb.start();

                int exitCode=process.waitFor();
                if(exitCode!=0){
                    String errorMsg;
                    try(Scanner s=new Scanner(process.getErrorStream()).useDelimiter("\\A")){
                        errorMsg=s.hasNext()?s.next():"Unknown error. Check if pom.xml exists in the module folder.";
                    }
                    SwingUtilities.invokeLater(()->JOptionPane.showMessageDialog(null,
                        "Module failed to launch.\n\nPath: "+projectDir+"\nExit Code: "+exitCode+"\n\nError:\n"+errorMsg,
                        "Launch Error",JOptionPane.ERROR_MESSAGE));
                }else{
                    System.out.println("Module closed: "+projectDir);
                }
            }catch(Exception ex){
                SwingUtilities.invokeLater(()->JOptionPane.showMessageDialog(null,
                    "System failed to execute command:\n"+ex.getMessage(),
                    "Fatal System Error",JOptionPane.ERROR_MESSAGE));
            }
        }).start();
    }
}