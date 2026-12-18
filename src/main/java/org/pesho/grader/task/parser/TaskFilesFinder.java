package org.pesho.grader.task.parser;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class TaskFilesFinder {
	
    public static Map<String, Map<String, Object>> find(String taskName, Path taskDir, List<Path> paths) {
		Map<String, Map<String, Object>> map = new HashMap<>();
		Map<String, List<String>> childrenMap = new HashMap<>();
		Map<String, Object> rootMap = new HashMap<>();
		rootMap.put("name", "");
		rootMap.put("path", "");
		childrenMap.put("", new ArrayList<>());
		rootMap.put("children", childrenMap.get(""));
		rootMap.put("size", 0);
		rootMap.put("modified", "");
		rootMap.put("isFile", false);
		map.put("", rootMap);
		
		Map<String, Object> parentMap = new HashMap<>();
		parentMap.put("name", "..");
		parentMap.put("path", "..");
		childrenMap.put("..", new ArrayList<>());
		parentMap.put("children", childrenMap.get(".."));
		parentMap.put("size", 0);
		parentMap.put("modified", "");
		parentMap.put("isFile", false);
		map.put("..", parentMap);
		
		try {
			for (Path path: paths) {
				Path parentPath = Optional.ofNullable(path.getParent()).orElse(Paths.get(taskName+".zip"));
				if (path.toString().isEmpty()) {
					path = Paths.get(taskName+".zip");
					parentPath = Paths.get("");
				}
				Map<String, Object> pathMap = new HashMap<>();
				pathMap.put("name", path.getFileName().toString());
				pathMap.put("parent", parentPath.toString());
				pathMap.put("parent_name", parentPath.getFileName().toString());
				if (path.toString().equals(taskName+".zip")) {
					pathMap.put("path", "");
					pathMap.put("modified", "");
				} else {
					pathMap.put("path", path.toString());
					pathMap.put("modified", taskDir.resolve(path).toFile().lastModified());
				}
				List<String> children = new ArrayList<>();
				pathMap.put("children", children);
				pathMap.put("size", taskDir.resolve(path).toFile().length());
				pathMap.put("isFile", taskDir.resolve(path).toFile().isFile());
				map.put(path.toString(), pathMap);
				childrenMap.put(path.toString(), children);
				
				if (path.toString().equals(taskName+".zip") || taskDir.resolve(path).toFile().isDirectory()) {
					children.add("..");
				}
				childrenMap.get(parentPath.toString()).add(path.toString());
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return map;
    }

}
