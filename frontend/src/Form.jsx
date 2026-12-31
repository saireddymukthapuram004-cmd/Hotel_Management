import { useState } from 'react';

// fields: [name, label, type | options[]]
export default function Form({ fields, initial = {}, action, onSubmit }) {
  const [values, setValues] = useState(initial);

  return (
    <form onSubmit={(e) => { e.preventDefault(); onSubmit(values); }}>
      {fields.map(([name, label, type = 'text']) => {
        const props = {
          required: true,
          value: values[name] ?? '',
          onChange: (e) => setValues({ ...values, [name]: e.target.value }),
        };
        return (
          <label key={name}>
            {label}
            {Array.isArray(type) ? (
              <select {...props}>
                <option value="">Select</option>
                {type.map((o) => <option key={o}>{o}</option>)}
              </select>
            ) : (
              <input type={type} min={type === 'number' ? 1 : undefined} {...props} />
            )}
          </label>
        );
      })}
      <button>{action}</button>
    </form>
  );
}
