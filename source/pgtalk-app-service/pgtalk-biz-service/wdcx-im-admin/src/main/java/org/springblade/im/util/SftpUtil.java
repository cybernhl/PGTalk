package org.springblade.im.util;

import com.jcraft.jsch.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;
import java.util.Properties;

/**
 * SFTP工具
 *
 * @author Tyd
 * @date 2021/02/07 20:09
 */
public class SftpUtil {

	static Session sshSession = null;

	/**
	 * 获取ChannelSftp
	 */
	public static ChannelSftp getConnectIP(String host, String sOnlineSftpPort, String username, String password) throws JSchException {
		int port = 0;
		if (!("".equals(sOnlineSftpPort)) && null != sOnlineSftpPort) {
			port = Integer.parseInt(sOnlineSftpPort);
		}
		JSch jsch = new JSch();
		jsch.getSession(username, host, port);
		sshSession = jsch.getSession(username, host, port);
		sshSession.setPassword(password);
		Properties sshConfig = new Properties();
		sshConfig.put("StrictHostKeyChecking", "no");
		sshSession.setConfig(sshConfig);
		sshSession.connect();
		Channel channel = sshSession.openChannel("sftp");
		channel.connect();
		ChannelSftp sftp = (ChannelSftp) channel;
		return sftp;
	}

	/**
	 * 上传
	 */
	public static void upload(String directory, String uploadFile, ChannelSftp sftp) throws SftpException, FileNotFoundException {
		try {
			sftp.cd(directory);
			File file = new File(uploadFile);
			sftp.put(new FileInputStream(file), file.getName());
		} finally {
			if (sftp.isConnected()) {
				sshSession.disconnect();
				sftp.disconnect();
			}

		}
	}

	/**
	 * 下载
	 */
	public static void download(String directory, String downloadFile, String saveFile, ChannelSftp sftp) {
		try {
			sftp.cd(directory);
			File file = new File(saveFile);
			sftp.get(downloadFile, new FileOutputStream(file));
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (sftp.isConnected()) {
				sshSession.disconnect();
				sftp.disconnect();
			}

		}
	}

	/**
	 * 查看
	 */
	public static List<String> check(String directory, ChannelSftp sftp) {
		List<String> fileList = new ArrayList<>();
		try {
			sftp.cd(directory);
			ListIterator a = sftp.ls(directory).listIterator();
			while (a.hasNext()) {
				fileList.add((String) a.next());
			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (sftp.isConnected()) {
				sshSession.disconnect();
				sftp.disconnect();
			}

		}
		return fileList;
	}

	/**
	 * 删除
	 */
	public static void delete(String directory, String deleteFile, ChannelSftp sftp) {
		try {
			sftp.cd(directory);
			sftp.rm(deleteFile);
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (sftp.isConnected()) {
				sshSession.disconnect();
				sftp.disconnect();
			}

		}
	}

}
