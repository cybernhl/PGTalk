package org.springblade.common.model;


public class MongoPage<T> extends PgPage {

	private int skip = 0;

	private int pageSize = 20;

	public int getSkip() {
		skip = (this.getPageNo() - 1) * this.getPageSize();
		return skip;
	}

	public void setSkip(int skip) {
		this.skip = skip;
	}

	@Override
	public int getPageSize() {
		return pageSize;
	}

	@Override
	public void setPageSize(int pageSize) {
		this.pageSize = pageSize;
	}
}
