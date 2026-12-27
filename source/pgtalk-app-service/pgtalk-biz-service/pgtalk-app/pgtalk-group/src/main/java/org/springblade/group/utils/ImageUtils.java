package org.springblade.group.utils;


import org.im4java.core.*;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * 图片组合
 *
 * @author Tyd
 * @date 2020/07/24 18:34
 */
public class ImageUtils {

    /**图片宽度*/
    private final static Integer PIC_WIDTH = 422;
    /**图片高度*/
    private final static Integer PIC_HEIGHT = 422;
    /**空白宽度*/
    private final static Integer PIC_SPACE = 14;

    /**小图片宽度*/
    private static Double LUMP_WIDTH = null;
    /**小图片起始点横坐标*/
    private static Double LUMP_POINT_X = null;
    /**小图片起始点纵坐标*/
    private static Double LUMP_POINT_Y = null;

    /***  思考笔记  可以跳过
     *  2 和 4 的区别  向下偏移量          0.5 LUMP_WIDTH+  0.5 PIC_SPACE
     *  3 和 4 的区别 第一张图向右偏移量   0.5 LUMP_WIDTH + 0.5 PIC_SPACE
     *  5 和 6 的区别 第一张图向右偏移量   0.5 LUMP_WIDTH+ 0.5 PIC_SPACE
     *  6 和 9 的区别 向下偏移量          0.5 LUMP_WIDTH+ 0.5 PIC_SPACE
     *  7 和 9 的区别 第一张图向右偏移量  LUMP_WIDTH+PIC_SPACE
     *  8 和 9 的区别 第一张图向右偏移量  0.5 LUMP_WIDTH+ 0.5 PIC_SPACE
     */

    // 围边使用的灰色
    private final static int [] COLOR_GREY_BGR = new int[] {230, 230, 230};

    //校对数组使用下标
    private static int flg = 0;

	/**
	 * 是否使用 GraphicsMagick
	 */
	private static final boolean USE_GRAPHICS_MAGICK_PATH = true;

	/**
	 * ImageMagick安装路径
	 */
	private static final String IMAGE_MAGICK_PATH = "/usr/local/imagemagick";

	/**
	 * GraphicsMagick 安装目录
	 */
	private static final String GRAPHICS_MAGICK_PATH = "/usr/local/GraphicsMagick-1.3.22";

	/**
	 * 水印图片路径
	 */
	private static String watermarkImagePath = "/home/app/watermark.png";

	/**
	 * 水印图片
	 */
	private static Image watermarkImage = null;

    /**
     * @param pics 图片列表
     * @param path 存储路径
     * @param fileName 存储图片名称
     * @return 成功 OR 失败
     */
    public static boolean getCombinationOfHead(List<String> pics, String path, String fileName){
        List<BufferedImage> bufferedImages = new ArrayList<BufferedImage>();

        // BufferedImage.TYPE_INT_RGB可以自己定义可查看API
        BufferedImage outImage = new BufferedImage(PIC_WIDTH, PIC_HEIGHT, BufferedImage.TYPE_INT_RGB);

        Graphics2D gra = outImage.createGraphics();
        //设置背景为蓝灰色
        gra.setColor(toColor(COLOR_GREY_BGR));
        //填满图片
        gra.fillRect(0, 0, PIC_WIDTH, PIC_HEIGHT);

        // 开始拼凑 根据图片的数量判断该生成哪种样式组合头像

        //图片数量
        Integer size = pics.size();
        //宽度  一行几张图片
        Integer sqrt = (int)Math.ceil(Math.sqrt(size));
        //计算出 单张图片宽度
        LUMP_WIDTH = (PIC_WIDTH - ((sqrt + 1.0) * PIC_SPACE))/sqrt;

        // 压缩图片所有的图片生成尺寸同意的 为 125*125
        for (int i = 0; i < pics.size(); i++) {
            BufferedImage resize2 = resize2(pics.get(i), LUMP_WIDTH.intValue(), LUMP_WIDTH.intValue(), true);
            bufferedImages.add(resize2);
        }

        //缺几个满伍
        int lack = 0;
        //计算起始点坐标
        if(size < sqrt*(sqrt-1)){//少一行 不满伍
            //缺几个满伍
            lack = sqrt*(sqrt-1) - size;
            //向右边偏移量
            LUMP_POINT_X = PIC_SPACE.doubleValue() + lack * (LUMP_WIDTH + PIC_SPACE) / 2;
            //向下偏移量
            LUMP_POINT_Y = PIC_SPACE.doubleValue() + LUMP_WIDTH/2.;
        }else if (size == sqrt*(sqrt-1)){//满伍少一行
            //向右边偏移量
            LUMP_POINT_X = PIC_SPACE.doubleValue();
            //向下偏移量
            LUMP_POINT_Y = PIC_SPACE.doubleValue() + LUMP_WIDTH/2.;
        }else if(size < sqrt*sqrt){//不满伍
            //缺几个满伍
            lack = sqrt*sqrt - size;
            //向右边偏移量
            LUMP_POINT_X = PIC_SPACE.doubleValue()+ lack * (LUMP_WIDTH + PIC_SPACE) / 2;
            LUMP_POINT_Y = PIC_SPACE.doubleValue();
        }else if (size == sqrt*sqrt){//满伍
            LUMP_POINT_X = PIC_SPACE.doubleValue();
            LUMP_POINT_Y = PIC_SPACE.doubleValue();
        }

        int line = lack==0?-1:0; //第几行图片
        int row = 0; //第几列图片
        for (int i = 0; i < bufferedImages.size(); i++){
            if ((i + lack) % sqrt == 0){
                line ++;
                row = 0;
            }
            if(line == 0){
                gra.drawImage(bufferedImages.get(i), LUMP_POINT_X.intValue() + (row++ * (PIC_SPACE+LUMP_WIDTH.intValue()))
                        , LUMP_POINT_Y.intValue(), null);
            }else{
                gra.drawImage(bufferedImages.get(i), PIC_SPACE + (row++ * (PIC_SPACE+LUMP_WIDTH.intValue()))
                        , LUMP_POINT_Y.intValue() + (line * (PIC_SPACE+LUMP_WIDTH.intValue())), null);
            }
        }

        File file = new File(path+fileName+".png");
        //文件如果存在先删除，再创建
        try {
            if(!file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
                if(file.exists()) {
                    file.delete();
                    if(!file.createNewFile()) {
                        System.out.println("创建失败！");
                    }
                }
            }
        }catch(IOException e) {
            e.printStackTrace();
        }

        //将图片写到文件
        try {
            return ImageIO.write(outImage, "png", file);
        } catch (IOException e) {
            return false;
        }
    }


    /**
     * 图片缩放
     * @param picPath 本地或网络图片路径
     * @param height 缩放后高度
     * @param width 缩放后宽度
     * @param fill 是否填充灰色
     * @return BufferedImage
     */
    public static BufferedImage resize2(String picPath, Integer height, Integer width, boolean fill){
        try {
            BufferedImage imageBuff =null;
            //简单判断是网络图片还是本地图片
            if(picPath.indexOf("https://")==0 || picPath.indexOf("http://")==0){
                imageBuff = ImageIO.read(new URL(picPath));
            }else{
                imageBuff = ImageIO.read(new File(picPath));
            }

            Image itemp = imageBuff.getScaledInstance(width, height, Image.SCALE_SMOOTH);

            double ratio = 0; // 缩放比例
            // 计算比例
            if ((imageBuff.getHeight() > height) || (imageBuff.getWidth() > width)) {
                if (imageBuff.getHeight() > imageBuff.getWidth()) {
                    ratio = height.doubleValue()/ imageBuff.getHeight();
                } else {
                    ratio = width.doubleValue() / imageBuff.getWidth();
                }
                AffineTransformOp op = new AffineTransformOp(AffineTransform.getScaleInstance(ratio, ratio), null);

                itemp = op.filter(imageBuff, null);
            }

            if (fill) {
                BufferedImage image = new BufferedImage(width, height,
                        BufferedImage.TYPE_INT_RGB);

                Graphics2D g = image.createGraphics();

                g.setColor(toColor(COLOR_GREY_BGR));

                g.fillRect(0, 0, width, height);

                if (width == itemp.getWidth(null))
                    g.drawImage(itemp, 0, (height - itemp.getHeight(null)) / 2,
                            itemp.getWidth(null), itemp.getHeight(null),
                            Color.white, null);
                else
                    g.drawImage(itemp, (width - itemp.getWidth(null)) / 2, 0,
                            itemp.getWidth(null), itemp.getHeight(null),
                            Color.white, null);
                g.dispose();
                itemp = image;
            }
            return (BufferedImage) itemp;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * @toColor 颜色索引转为颜色
     * @param colorRoot 颜色索引
     * @return 颜色
     */
    private static Color toColor(int[] colorRoot) {
        if(colorRoot.length>=3) {
            return new Color(colorRoot[0], colorRoot[1], colorRoot[2]);
        }else {
            return null;
        }
    }

	/**
	 * 旋转图片
	 *
	 * @param srcImagePath 源图片路径
	 * @param destImagePath 目标图片路径
	 * @param angle 旋转的角度
	 * @return
	 * @throws Exception
	 */
	public static void rotate(String srcImagePath, String destImagePath, Double angle)
		throws Exception {
		File sourceFile = new File(srcImagePath);
		if (!sourceFile.exists() || !sourceFile.canRead() || !sourceFile.isFile()) {
			return;
		}
		angle = angle % 360;
		if (angle <= 0) {
			angle = 360 + angle;
		}

		BufferedImage buffimg = ImageIO.read(sourceFile);
		int w = buffimg.getWidth();
		int h = buffimg.getHeight();
		// 目标图片
		// if (w > h) { //如果宽度不大于高度则旋转过后图片会变大
		ImageCommand cmd = getImageCommand(CommandType.convert);
		IMOperation operation = new IMOperation();
		operation.addImage(srcImagePath);
		operation.rotate(angle);
		operation.addRawArgs("+profile", "*");
		operation.addImage(destImagePath);
		cmd.run(operation);
		// }
	}

	/**
	 * 等比缩放图片（如果width为空，则按height缩放; 如果height为空，则按width缩放）
	 *
	 * @param srcImagePath 源图片路径
	 * @param destImagePath 目标图片路径
	 * @param width 缩放后的宽度
	 * @param height 缩放后的高度
	 * @throws Exception
	 */
	public static void scaleResize(String srcImagePath, String destImagePath, Integer width,
								   Integer height) throws Exception {
		IMOperation op = new IMOperation();
		op.addImage(srcImagePath);
		op.sample(width, height);
		op.addRawArgs("+profile", "*");
		op.addImage(createDirectory(destImagePath));
		ImageCommand cmd = getImageCommand(CommandType.convert);
		cmd.run(op);
	}

	/**
	 * 获取 ImageCommand
	 *
	 * @param command 命令类型
	 * @return
	 */
	private static ImageCommand getImageCommand(CommandType command) {
		ImageCommand cmd = null;
		switch (command) {
			case convert:
				cmd = new ConvertCmd(USE_GRAPHICS_MAGICK_PATH);
				break;
			case identify:
				cmd = new IdentifyCmd(USE_GRAPHICS_MAGICK_PATH);
				break;
			case compositecmd:
				cmd = new CompositeCmd(USE_GRAPHICS_MAGICK_PATH);
				break;
		}
		if (cmd != null && System.getProperty("os.name").toLowerCase().indexOf("windows") != -1) {
			cmd.setSearchPath(USE_GRAPHICS_MAGICK_PATH ? GRAPHICS_MAGICK_PATH : IMAGE_MAGICK_PATH);
		}
		return cmd;
	}

	/**
	 * 命令类型
	 *
	 * @author hailin0@yeah.net
	 * @createDate 2016年6月5日
	 *
	 */
	private enum CommandType {
		convert("转换处理"), identify("图片信息"), compositecmd("图片合成");
		private String name;

		CommandType(String name) {
			this.name = name;
		}
	}

	/**
	 * 创建目录
	 *
	 * @param path
	 * @return path
	 */
	private static String createDirectory(String path) {
		File file = new File(path);
		if (!file.exists())
			file.getParentFile().mkdirs();
		return path;
	}
}
