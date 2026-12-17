package inventori_barang;

import java.io.File;
import java.io.InputStream;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.xml.JRXmlLoader;

/**
 * Memuat template laporan (.jrxml). Dibaca dari folder src/report jika ada
 * (saat dijalankan dari NetBeans), jika tidak dibaca dari dalam file jar.
 */
public class ReportFile {
    public static JasperDesign load(String name) throws JRException {
        File file = new File("src/report/" + name);
        if (file.exists()) {
            return JRXmlLoader.load(file);
        }
        InputStream in = ReportFile.class.getResourceAsStream("/report/" + name);
        if (in == null) {
            throw new JRException("File laporan tidak ditemukan: " + name);
        }
        return JRXmlLoader.load(in);
    }
}
