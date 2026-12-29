/** The choices of a menu, made from a list of labels. */
const LabelOptions = ({ labels }) =>
  Object.entries(labels).map(([value, label]) => (
    <option key={value} value={value}>
      {label}
    </option>
  ));

export default LabelOptions;
