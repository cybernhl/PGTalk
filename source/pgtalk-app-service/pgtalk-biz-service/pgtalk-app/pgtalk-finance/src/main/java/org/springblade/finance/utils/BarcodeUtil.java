package org.springblade.finance.utils;

/**
 * 条形码生成
 *
 * @author Tyd
 * @date 2021/03/24 15:19
 */

import org.apache.commons.lang.ObjectUtils;
import org.apache.commons.lang.StringUtils;
import org.krysalis.barcode4j.HumanReadablePlacement;
import org.krysalis.barcode4j.impl.code128.Code128Bean;
import org.krysalis.barcode4j.impl.code39.Code39Bean;
import org.krysalis.barcode4j.output.bitmap.BitmapCanvasProvider;
import org.krysalis.barcode4j.tools.UnitConv;
import sun.misc.BASE64Encoder;

import java.awt.image.BufferedImage;
import java.io.*;
import java.util.Calendar;


public class BarcodeUtil {
    // 阿里云API的bucket名称
    public static final String BACKET_NAME = "hxl-upload";
    // 阿里云API的文件夹名称
    public static final String FOLDER = "code/";
    // 图片访问地址
    public static final String URL = "https://hxl-upload.oss-cn-hangzhou.aliyuncs.com/";

    /**
     * 生成文件
     *
     * @param msg
     * @param path
     * @return
     */
    public static File generateFile(String msg, String path) {
        File file = new File(path);
        try {
            generate(msg, new FileOutputStream(file));
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
        return file;
    }

    /**
     * 生成字节
     *
     * @param msg
     * @return
     */
	public static byte[] generateByte(String msg) {
		ByteArrayOutputStream ous = new ByteArrayOutputStream();
		generate(msg, ous);
		return ous.toByteArray();
	}

    /**
     * 生成并转Base64
     * @param msg
     * @return
     */
	public static String generateBase64(String msg) {
        ByteArrayOutputStream ous = new ByteArrayOutputStream();
        generate(msg, ous);
        BASE64Encoder encoder = new BASE64Encoder();
        String binary = encoder.encodeBuffer(ous.toByteArray()).trim().replaceAll("\r\n", "");
        return binary;
	}

    /**
     * 生成字节
     *
     * @param msg
     * @return
     */
    public static InputStream generate(String msg) {
        ByteArrayOutputStream ous = new ByteArrayOutputStream();
        generate(msg, ous);
        InputStream inputStream = new ByteArrayInputStream(ous.toByteArray());
        return inputStream;
    }

    /**
     * 生成到流
     *
     * @param msg
     * @param ous
     */
    public static void generate(String msg, OutputStream ous) {
        if (StringUtils.isEmpty(msg) || ous == null) {
            return;
        }

        Code39Bean bean = new Code39Bean();
        //设计方案 ： 140 ， 1.5

        // 精细度 每英寸所打印的点数或线数,用来表示打印机打印分辨率。
        final int dpi = 200;
//        final int dpi = 300;
        // module宽度
//        final double moduleWidth = UnitConv.in2mm(2.3f / dpi);
        final double moduleWidth = UnitConv.mm2in(6.2);
        bean.setBarHeight(14);
        // 配置对象
        bean.setModuleWidth(moduleWidth);
//        bean.setHeight(14);
        bean.setWideFactor(3);
        bean.doQuietZone(false);
        // 设置不显示字符
        bean.setMsgPosition(HumanReadablePlacement.HRP_NONE);
        String format = "image/png";
        try {

            // 输出到流
            BitmapCanvasProvider canvas = new BitmapCanvasProvider(ous, format, dpi, BufferedImage.TYPE_BYTE_BINARY, false, 0);

            // 生成条形码
            bean.generateBarcode(canvas, msg);

            // 结束绘制
            canvas.finish();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 生成code128条形码
     *
     * @param height        条形码的高度
     * @param width         条形码的宽度
     * @param message       要生成的文本
     * @param withQuietZone 是否两边留白
     * @param hideText      隐藏可读文本
     * @return 图片对应的字节码
     */
    public static byte[] generateBarCode128(String message, Double height, Double width, boolean withQuietZone,
                                            boolean hideText) {
        Code128Bean bean = new Code128Bean();
        // 分辨率
        int dpi = 300;
        // 设置两侧是否留白
        bean.doQuietZone(withQuietZone);

        // 设置条形码高度和宽度
        bean.setBarHeight((double) ObjectUtils.defaultIfNull(height, 9.0D));
        if (width != null) {
            bean.setModuleWidth(width);
        }
        // 设置文本位置（包括是否显示）
        if (hideText) {
            bean.setMsgPosition(HumanReadablePlacement.HRP_NONE);
        }
        // 设置图片类型
        String format = "image/png";

        ByteArrayOutputStream ous = new ByteArrayOutputStream();
        BitmapCanvasProvider canvas = new BitmapCanvasProvider(ous, format, dpi, BufferedImage.TYPE_BYTE_BINARY, false,
                0);

        // 生产条形码
        bean.generateBarcode(canvas, message);
        try {
            canvas.finish();
        } catch (IOException e) {
            // ByteArrayOutputStream won't happen
        }

        return ous.toByteArray();
    }

    public static void generateBarCode128(String message, Double height, Double width, boolean withQuietZone,
                                            boolean hideText, OutputStream ous) {
        Code128Bean bean = new Code128Bean();
        // 分辨率
        int dpi = 300;
        // 设置两侧是否留白
        bean.doQuietZone(withQuietZone);

        // 设置条形码高度和宽度
        bean.setBarHeight((double) ObjectUtils.defaultIfNull(height, 9.0D));
        if (width != null) {
            bean.setModuleWidth(width);
        }
        // 设置文本位置（包括是否显示）
        if (hideText) {
            bean.setMsgPosition(HumanReadablePlacement.HRP_NONE);
        }
        // 设置图片类型
        String format = "image/png";

        BitmapCanvasProvider canvas = new BitmapCanvasProvider(ous, format, dpi, BufferedImage.TYPE_BYTE_BINARY, false,
                0);

        // 生产条形码
        bean.generateBarcode(canvas, message);
        try {
            canvas.finish();
        } catch (IOException e) {
            // ByteArrayOutputStream won't happen
        }
    }

    /**
     * 获取code39条形码
     *
     * @param msg
     * @return
     */
    public static String getBarcode(String msg) {
        Calendar calendar = Calendar.getInstance();
        String fileName = calendar.getTimeInMillis() + ".png";// 生成随机文件名
        InputStream inputStream = generate(msg);
        return URL + FOLDER + fileName;
    }

    /**
     * 获取code128条形码
     *
     * @param msg
     * @return
     */
    public static String getBarcode128(String msg) {
        byte[] bytes = generateBarCode128(msg, 10.0, 0.4, false, true);
        // ByteArrayInputStream bin = new ByteArrayInputStream(bytes);
        Calendar calendar = Calendar.getInstance();
        String fileName = calendar.getTimeInMillis() + ".png";// 生成随机文件名
        InputStream inputStream = new ByteArrayInputStream(bytes);
        return URL + FOLDER + fileName;
    }

    public static void getBarcode128(String msg, String path) {
        File file = new File(path);
        try {
            generateBarCode128(msg, 10.0, 0.4, false, true, new FileOutputStream(file));
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }


    public static void main(String[] args) {
        String text1 = "*100329X49*";
        String text2 = "*0058891088000015*";
        String text3 = "*032944000000999*";
        generateFile(text1, "E:/barCode1.png");
        generateFile(text2, "E:/barCode2.png");
        generateFile(text3, "E:/barCode3.png");

        /*long startTime = System.currentTimeMillis();

        byte[] bytes1 = generateByte(text1);
        byte[] bytes2 = generateByte(text2);
        byte[] bytes3 = generateByte(text3);
        BASE64Encoder encoder = new BASE64Encoder();
        String binary1 = encoder.encodeBuffer(bytes1).trim();
        String binary2 = encoder.encodeBuffer(bytes2).trim();
        String binary3 = encoder.encodeBuffer(bytes3).trim();
        System.out.println(binary1.replaceAll("\r\n", ""));
        System.out.println(binary2.replaceAll("\r\n", ""));
        System.out.println(binary3.replaceAll("\r\n", ""));
        System.out.println("=====耗时" +  (System.currentTimeMillis() - startTime));*/
    }
}
