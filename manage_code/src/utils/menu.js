import toolUtil from '@/utils/toolUtil'
const menu = {
	list() {
		if(toolUtil.storageGet("menus")) {
		    try {
		    	return JSON.parse(toolUtil.storageGet("menus"));
		    } catch (error) {
		    	toolUtil.storageRemove("menus");
		    	return null;
		    }
		} else {
		    return null;
		}
	}
}
export default menu;
