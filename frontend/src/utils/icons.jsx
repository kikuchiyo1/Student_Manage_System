// 菜单图标字符串 -> Ant Design 图标组件映射
import {
  DashboardOutlined, TeamOutlined, SolutionOutlined, BookOutlined,
  ClusterOutlined, UserOutlined, BarChartOutlined, RobotOutlined,
  AlertOutlined, SafetyOutlined, FileTextOutlined, TableOutlined,
  EditOutlined, CheckCircleOutlined, TrophyOutlined, StarOutlined
} from '@ant-design/icons'

const iconMap = {
  DashboardOutlined, TeamOutlined, SolutionOutlined, BookOutlined,
  ClusterOutlined, UserOutlined, BarChartOutlined, RobotOutlined,
  AlertOutlined, SafetyOutlined, FileTextOutlined, TableOutlined,
  EditOutlined, CheckCircleOutlined, TrophyOutlined, StarOutlined
}

export function renderIcon(iconName) {
  const Icon = iconMap[iconName]
  return Icon ? <Icon /> : null
}
