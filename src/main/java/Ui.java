import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

final class Ui {
    static final Color BG=new Color(20,22,27), PANEL=new Color(27,30,37), LINE=new Color(51,57,68), FG=new Color(228,233,241), MUTED=new Color(155,168,186), BLUE=new Color(88,161,238), GREEN=new Color(67,204,157), ORANGE=new Color(241,171,88);
    static void init(){try {UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());} catch(Exception ignored){} for(String k:new String[]{"Panel.background","Viewport.background","OptionPane.background","Table.background","TextArea.background","TextField.background","List.background","ComboBox.background","Spinner.background"})UIManager.put(k,PANEL); for(String k:new String[]{"Label.foreground","Button.foreground","CheckBox.foreground","TextArea.foreground","TextField.foreground","Table.foreground","List.foreground","ComboBox.foreground","OptionPane.messageForeground"})UIManager.put(k,FG);UIManager.put("Button.background",LINE);UIManager.put("CheckBox.background",PANEL);UIManager.put("Table.selectionBackground",new Color(38,78,113));UIManager.put("Table.selectionForeground",FG);UIManager.put("TextArea.caretForeground",FG);UIManager.put("TextField.caretForeground",FG);UIManager.put("Table.gridColor",LINE);UIManager.put("TableHeader.background",LINE);UIManager.put("TableHeader.foreground",FG);UIManager.put("TabbedPane.background",PANEL);UIManager.put("TabbedPane.foreground",FG);UIManager.put("ToolTip.background",PANEL);UIManager.put("ToolTip.foreground",FG);}
    static JPanel panel(LayoutManager layout){JPanel p=new JPanel(layout);p.setBackground(PANEL);return p;}
    static JPanel row(){return panel(new FlowLayout(FlowLayout.LEFT,8,5));}
    static JLabel label(String s){JLabel l=new JLabel(s);l.setForeground(FG);return l;}
    static JLabel heading(String s){JLabel l=label(s);l.setFont(l.getFont().deriveFont(Font.BOLD,19f));return l;}
    static JButton button(String s,Runnable r){JButton b=new JButton(s);b.setFocusPainted(false);b.addActionListener(e->r.run());return b;}
    static JPanel header(String title,String sub){JPanel p=panel(new GridLayout(2,1,0,4));p.setBorder(new EmptyBorder(10,14,10,14));p.add(heading(title));JLabel l=label(sub);l.setForeground(MUTED);p.add(l);return p;}
    static void error(Component parent,Throwable e){Throwable c=e.getCause()==null?e:e.getCause();JOptionPane.showMessageDialog(parent,c.getMessage()==null?c.toString():c.getMessage(),"Operation failed",JOptionPane.ERROR_MESSAGE);}
    static <T> void work(Component parent,JButton trigger,JLabel status,String msg,Callable<T> job,Consumer<T> done){if(trigger!=null)trigger.setEnabled(false);status.setText(msg);new SwingWorker<T,Void>(){protected T doInBackground()throws Exception{return job.call();}protected void done(){try{done.accept(get());}catch(Exception e){status.setText("Operation failed");error(parent,e);}finally{if(trigger!=null)trigger.setEnabled(true);}}}.execute();}
    static File pick(Component parent,boolean save,String title){JFileChooser fc=new JFileChooser();fc.setDialogTitle(title);return (save?fc.showSaveDialog(parent):fc.showOpenDialog(parent))==JFileChooser.APPROVE_OPTION?fc.getSelectedFile():null;}
    static void table(JTable t){t.setRowHeight(25);t.setAutoCreateRowSorter(true);t.setFillsViewportHeight(true);t.setShowVerticalLines(false);t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);}
    static void capture(JFrame frame,File f)throws Exception{javax.swing.SwingUtilities.invokeAndWait(()->{frame.setVisible(true);frame.validate();});Thread.sleep(300);java.awt.image.BufferedImage img=new java.awt.image.BufferedImage(frame.getWidth(),frame.getHeight(),java.awt.image.BufferedImage.TYPE_INT_RGB);javax.swing.SwingUtilities.invokeAndWait(()->{Graphics2D g=img.createGraphics();frame.paint(g);g.dispose();});javax.imageio.ImageIO.write(img,"png",f);}
    static JFrame frame(String name){JFrame f=new JFrame(name);f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);f.setSize(1180,770);f.setMinimumSize(new Dimension(850,620));f.setLocationRelativeTo(null);return f;}
}
