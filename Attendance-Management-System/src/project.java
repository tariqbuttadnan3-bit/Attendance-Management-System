import java.awt.*;
import javax.swing.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.io.*;

public class project extends JFrame{
    static int nst;
    static String[] stu;
    static String[] att;
    static String date;

    JTextField stufield = new JTextField(5);
    JTextField datefield = new JTextField(10);
    JTextArea disparea = new JTextArea(30,40);

    JButton addstudate = new JButton("Add Students & date");
    JButton markatt = new JButton("Mark Attendance");
    JButton showatt = new JButton("Show Attendance");
    JButton updname = new JButton("Update Name");
    JButton updatt = new JButton("Update Attendance");
    JButton delstu = new JButton("Delete Student");
    JButton viewhist = new JButton("View History");
    JButton reset = new JButton("Reset all data");


    public project() {
        setTitle("Attendance management system");
        setSize(1500, 800);
        setResizable(false);
        setDefaultCloseOperation(EXIT_ON_CLOSE);


        setLayout(new BorderLayout());
        JPanel p = new JPanel(new FlowLayout());

        p.add(new JLabel("No. of students:"));
        p.add(stufield);
        p.add(new JLabel("Date (dd-mm-yyyy):"));
        p.add(datefield);

        p.add(addstudate);
        p.add(markatt);
        p.add(showatt);
        p.add(updname);
        p.add(updatt);
        p.add(delstu);
        p.add(viewhist);
        p.add(reset);

        add(p, BorderLayout.NORTH);

        disparea.setLineWrap(true);
        disparea.setWrapStyleWord(true);
        disparea.setEditable(false);
        JScrollPane scroll = new JScrollPane(disparea);
        add(scroll, BorderLayout.CENTER);

        setVisible(true);

        viewhist.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                File f = new File("file.txt");
                File f1 = new File("newfile.txt");
                if ((!f.exists() || f.length()==0) && (!f1.exists() || f1.length()==0)){
                    JOptionPane.showMessageDialog(project.this,"No data to show");
                }
                loadHistory();
            }
        });

        reset.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int c = JOptionPane.showConfirmDialog(project.this,"Are you sure you want to delete all data?","Confirm Reset",JOptionPane.YES_NO_OPTION);
                if (c==JOptionPane.YES_OPTION){
                    try(BufferedWriter w = new BufferedWriter(new FileWriter("file.txt"))){
                        JOptionPane.showMessageDialog(project.this,"All dta has been cleared.");
                        disparea.setText("");
                    }catch (IOException x){
                        JOptionPane.showMessageDialog(project.this,"Error resetting file: "+x.getMessage());
                    }
                }
            }
        });

        addstudate.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    nst = Integer.parseInt(stufield.getText().trim());
                    if (nst <= 0) {
                        JOptionPane.showMessageDialog(project.this, "Enter positive number");
                        return;
                    }
                    stu = new String[nst];
                    att = new String[nst];

                    for (int i = 0; i < nst; i++) {
                        String name = JOptionPane.showInputDialog("Enter name of student " + (i + 1));
                        if (name == null || name.trim().isEmpty()) {
                            JOptionPane.showMessageDialog(project.this, "Name cannot be empty");
                            i--;
                        } else {
                            stu[i] = name.trim();
                        }
                    }

                    date = datefield.getText().trim();
                    if (date.isEmpty()) {
                        JOptionPane.showMessageDialog(project.this, "Please enter date");
                    } else {
                        JOptionPane.showMessageDialog(project.this, "Students and date saved");
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(project.this, "Please enter valid number of students");
                }
            }
        });

        markatt.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (stu == null) {
                    String d = JOptionPane.showInputDialog("Enter date of attendance to load:");
                    if (d == null || d.trim().isEmpty()) return;
                    if (!pastData(d.trim())) {
                        JOptionPane.showMessageDialog(project.this, "Date not found in file");
                        return;
                    }
                }


                for (int i = 0; i < stu.length; i++) {
                    if (stu[i] == null) continue;

                    while (true) {
                        String attinp = JOptionPane.showInputDialog("Is " + stu[i] + " present? (P/A)");
                        if (attinp == null) return;
                        attinp = attinp.trim().toUpperCase();
                        if (attinp.equals("P") || attinp.equals("A")) {
                            att[i] = attinp;
                            break;
                        } else {
                            JOptionPane.showMessageDialog(project.this, "Only enter P or A");
                        }
                    }
                }
                JOptionPane.showMessageDialog(project.this, "Attendance marked");
                fileData();
            }
        });

        showatt.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (stu == null) {
                    String d = JOptionPane.showInputDialog("Enter date of attendance to load:");
                    if (d == null || d.trim().isEmpty()) return;
                    if (!pastData(d.trim())) {
                        JOptionPane.showMessageDialog(project.this, "Date not found in file");
                        return;
                    }
                }


                disparea.setText("Attendance on " + date + ":\n");
                int prestu = 0;
                int total = 0;

                for (int i = 0; i < stu.length; i++) {
                    if (stu[i] == null) continue;
                    String attstat = (att[i] == null) ? "Not Marked" : (att[i].equals("P") ? "Present" : "Absent");
                    disparea.append(stu[i] + " - " + attstat + "\n");

                    if (att[i] != null) {
                        total++;
                        if (att[i].equals("P")) prestu++;
                    }
                }

                disparea.append("\nTotal Present: " + prestu + "/" + total);
                if (total > 0) {
                    double avg = (prestu * 100.0) / total;
                    disparea.append(String.format("\nAverage attendance: %.2f%%", avg));
                }
            }
        });

        updname.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String d = JOptionPane.showInputDialog(project.this,"Enter date to update name:");
                if (d == null || d.trim().isEmpty()) return;

                if (!pastData(d.trim())) {
                    JOptionPane.showMessageDialog(project.this, "Date not found");
                    return;
                }


                String prename = JOptionPane.showInputDialog("Enter current name");
                if (prename == null || prename.trim().isEmpty()) return;

                int ind = stunameloop(prename.trim());
                if (ind == -1) {
                    JOptionPane.showMessageDialog(project.this, "Name don't exist");
                    return;
                }

                String nname = JOptionPane.showInputDialog("Enter new name");
                if (nname == null || nname.trim().isEmpty()) {
                    JOptionPane.showMessageDialog(project.this, "Name cannot be empty");
                    return;
                }

                stu[ind] = nname.trim();
                updfile();
                JOptionPane.showMessageDialog(project.this, "Name updated");
            }
        });

        updatt.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String d = JOptionPane.showInputDialog(project.this,"Enter date to update attendance:");
                if (d == null || d.trim().isEmpty()) return;

                if (!pastData(d.trim())) {
                    JOptionPane.showMessageDialog(project.this, "Date not found");
                    return;
                }


                String prename = JOptionPane.showInputDialog("Enter name to update attendance");
                if (prename == null || prename.trim().isEmpty()) return;

                int ind = stunameloop(prename.trim());
                if (ind == -1) {
                    JOptionPane.showMessageDialog(project.this, "Student not found");
                    return;
                }

                String nstat = JOptionPane.showInputDialog("Enter new status (P/A)");
                if (nstat == null || (!nstat.equalsIgnoreCase("P") && !nstat.equalsIgnoreCase("A"))) {
                    JOptionPane.showMessageDialog(project.this, "Only enter P or A");
                    return;
                }

                att[ind] = nstat.trim();
                updfile();
                JOptionPane.showMessageDialog(project.this, "Attendance updated");
            }
        });

        delstu.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String d = JOptionPane.showInputDialog(project.this,"Enter date to delete student:");
                if (d == null || d.trim().isEmpty()) return;

                if (!pastData(d.trim())) {
                    JOptionPane.showMessageDialog(project.this, "Date not found");
                    return;
                }


                String delname = JOptionPane.showInputDialog("Enter name to delete");
                if (delname==null || delname.trim().isEmpty()) return;

                int ind = stunameloop(delname.trim());
                if (ind==-1){
                    JOptionPane.showMessageDialog(project.this,"Student not found");
                    return;
                }

                stu[ind] = null;
                att[ind] = null;
                updfile();
                JOptionPane.showMessageDialog(project.this,"Student deleted");
            }
        });
    }

    int stunameloop(String name) {
        for (int i = 0; i < stu.length; i++) {
            if (stu[i] != null && stu[i].equalsIgnoreCase(name)) {
                return i;
            }
        }
        return -1;
    }

    void loadHistory() {
        try (BufferedReader r = new BufferedReader(new FileReader("file.txt"))) {
            StringBuilder sb = new StringBuilder();
            String l;
            while ((l = r.readLine()) != null) {
                sb.append(l).append("\n");
            }
            disparea.setText(sb.toString());
        } catch (FileNotFoundException e) {
            JOptionPane.showMessageDialog(this, "No History file found.");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error reading file: " + e.getMessage());
        }
    }


    void fileData(){
        try(BufferedWriter f = new BufferedWriter(new FileWriter("file.txt",true))){
            if (stu==null || att==null || date==null){
                JOptionPane.showMessageDialog(this,"No data to save");
                return;
            }
            f.write("Date: "+date);
            f.newLine();
            for (int i=0; i<stu.length; i++){
                if (stu[i]!=null && att[i]!=null){
                    f.write(stu[i]+" - "+(att[i].equalsIgnoreCase("P")?"Present":"Absent"));
                    f.newLine();
                }
            }
            f.write("---");
            f.newLine();
        }catch (IOException e){
            JOptionPane.showMessageDialog(this,"Error saving file: "+e.getMessage());
        }
    }

    boolean pastData(String d) {
        try (BufferedReader r = new BufferedReader(new FileReader("file.txt"))) {
            String l;
            while ((l = r.readLine()) != null) {
                if (l.equals("Date: " + d)) {
                    date = d;

                    int count = 0;
                    while ((l = r.readLine()) != null && !l.equals("---")) {
                        if (l.contains(" - ")) count++;
                    }

                    stu = new String[count];
                    att = new String[count];
                    r.close();

                    BufferedReader r2 = new BufferedReader(new FileReader("file.txt"));
                    while ((l = r2.readLine()) != null) {
                        if (l.equals("Date: " + d)) {
                            int i = 0;
                            while ((l = r2.readLine()) != null && !l.equals("---")) {
                                String[] ab = l.split(" - ");
                                if (ab.length == 2) {
                                    stu[i] = ab[0].trim();
                                    att[i] = ab[1].trim().equalsIgnoreCase("Present") ? "P" : "A";
                                    i++;
                                }
                            }
                            break;
                        }
                    }
                    r2.close();
                    return true;
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error loading data: " + e.getMessage());
        }
        return false;
    }


    void updfile() {
        File f = new File("file.txt");
        File f1 = new File("newfile.txt");

        if (date == null || stu == null || att == null) {
            JOptionPane.showMessageDialog(project.this, "No data loaded to update");
            return;
        }

        try (BufferedReader r = new BufferedReader(new FileReader(f));
             BufferedWriter w = new BufferedWriter(new FileWriter(f1))) {

            String l;
            boolean found = false;

            while ((l = r.readLine()) != null) {
                if (l.startsWith("Date: ")) {
                    if (l.equals("Date: " + date)) {
                        found = true;

                        w.write("Date: " + date);
                        w.newLine();
                        for (int i = 0; i < stu.length; i++) {
                            if (stu[i] != null && att[i] != null) {
                                w.write(stu[i] + " - " + (att[i].equalsIgnoreCase("P") ? "Present" : "Absent"));
                                w.newLine();
                            }
                        }
                        w.write("---");
                        w.newLine();

                        while ((l = r.readLine()) != null && !l.equals("---")) {

                        }
                        continue;
                    }
                }
                w.write(l);
                w.newLine();
            }

            if (!found && stu != null && att != null && date != null) {
                w.write("Date: " + date);
                w.newLine();
                for (int i = 0; i < stu.length; i++) {
                    if (stu[i] != null && att[i] != null) {
                        w.write(stu[i] + " - " + (att[i].equalsIgnoreCase("P") ? "Present" : "Absent"));
                        w.newLine();
                    }
                }
                w.write("---");
                w.newLine();
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(project.this, "File update error: " + e.getMessage());
            return;
        }

        if (!f.delete() || !f1.renameTo(f)) {
            JOptionPane.showMessageDialog(project.this, "Could not update file");
        }
    }

    public static void main(String[] args) {
        new project();
    }
}
